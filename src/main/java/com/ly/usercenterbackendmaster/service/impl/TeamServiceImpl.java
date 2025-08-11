package com.ly.usercenterbackendmaster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ly.usercenterbackendmaster.model.domain.UserTeam;
import com.ly.usercenterbackendmaster.model.dto.TeamQuery;
import com.ly.usercenterbackendmaster.model.enums.ErrorCode;
import com.ly.usercenterbackendmaster.exception.BusinessException;
import com.ly.usercenterbackendmaster.model.domain.Team;
import com.ly.usercenterbackendmaster.model.domain.User;
import com.ly.usercenterbackendmaster.model.enums.TeamStatusEnum;
import com.ly.usercenterbackendmaster.model.request.TeamJoinRequest;
import com.ly.usercenterbackendmaster.model.request.TeamQuitRequest;
import com.ly.usercenterbackendmaster.model.request.TeamUpdateRequest;
import com.ly.usercenterbackendmaster.model.vo.TeamUserVO;
import com.ly.usercenterbackendmaster.model.vo.UserVO;
import com.ly.usercenterbackendmaster.service.TeamService;
import com.ly.usercenterbackendmaster.mapper.TeamMapper;
import com.ly.usercenterbackendmaster.service.UserService;
import com.ly.usercenterbackendmaster.service.UserTeamService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
* @author luvpomelo
* @description 针对表【team(队伍表)】的数据库操作Service实现
* @createDate 2025-07-11 17:08:46
*/
@Service
public class TeamServiceImpl extends ServiceImpl<TeamMapper, Team>
    implements TeamService{

    @Resource
    private UserTeamService userTeamService;

    @Resource
    private UserService userService;

    @Resource
    private RedissonClient redissonClient;

    @Override
    public long addTeam(Team team, User loginUser) {
        // 1. 请求参数是否为空
        if (team == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 2. 是否登录，未登录不能创建
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        // 3. 校验信息
        // ① 队伍人数大于 > 0 小于 < 20
        int maxNum = Optional.ofNullable(team.getMaxNum()).orElse(0);
        if (maxNum < 0 || maxNum > 20) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "队伍人数不合法");
        }
        // ② 队伍标题 <= 20
        String name = team.getName();
        if (StringUtils.isBlank(name) || name.length() > 20) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "队伍标题不合法");
        }
        // ③ 队伍描述 <= 512
        String description = team.getDescription();
        if (StringUtils.isNotBlank(description) && description.length() > 512) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "队伍描述不合法");
        }
        // ④ 队伍是否公开 status 默认为 0，表示公开
        int status = Optional.ofNullable(team.getStatus()).orElse(0);
        TeamStatusEnum teamStatusEnum = TeamStatusEnum.of(status);
        if (teamStatusEnum == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "队伍状态不合法");
        }
        // ⑤ 如果队伍是加密状态一定要有密码且密码要 <= 32
        if (teamStatusEnum.equals(TeamStatusEnum.SECRET)) {
            String password = team.getPassword();
            if (StringUtils.isBlank(password) || password.length() > 32) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "队伍密码不合法");
            }
        }
        // ⑥ 超时时间 > 当前时间
        Date expireTime = team.getExpireTime();
        if (expireTime != null && expireTime.before(new Date())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "队伍过期时间不合法");
        }
        // ⑦ 校验用户最多创建 5 个队伍
        // todo 有 bug，可能会同时创建 100 个队伍
        QueryWrapper<Team> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", loginUser.getId());
        long teamCount = this.count(queryWrapper);
        if (teamCount >= 5) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "创建队伍数量已达上限");
        }
        // 4. 插入队伍信息到队伍表
        // todo 4、5需要保证操作的原子性，需要加事务
        team.setId(null);
        team.setUserId(loginUser.getId());
        boolean result = this.save(team);
        if (!result) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "创建队伍失败");
        }
        // 5. 插入用户-队伍关系到 user_team 表
        UserTeam userTeam = new UserTeam();
        userTeam.setUserId(loginUser.getId());
        userTeam.setTeamId(team.getId());
        userTeam.setJoinTime(new Date());
        result = userTeamService.save(userTeam);
        if (!result) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "创建队伍失败");
        }
        return team.getId();
    }

    @Override
    public List<TeamUserVO> listTeams(TeamQuery teamQuery, boolean is_admin) {
        QueryWrapper<Team> queryWrapper = new QueryWrapper<>();
        if (teamQuery != null) {
            // 根据队伍 id 查询
            Long id = teamQuery.getId();
            if (id != null && id > 0) {
                queryWrapper.eq("id", id);
            }
            // 根据队伍 id 列表查询
            List<Long> idList = teamQuery.getIdList();
            if (CollectionUtils.isNotEmpty(idList)) {
                queryWrapper.in("id", idList);
            }
            // 根据搜索关键词查询
            String searchText = teamQuery.getSearchText();
            if (StringUtils.isNotBlank(searchText)) {
                queryWrapper.like("name", searchText).or().like("description", searchText);
            }
            // 根据队伍名称查询
            String name = teamQuery.getName();
            if (StringUtils.isNotBlank(name)) {
                queryWrapper.like("name", name);
            }
            // 根据队伍描述查询
            String description = teamQuery.getDescription();
            if (StringUtils.isNotBlank(description)) {
                queryWrapper.like("description", description);
            }
            // 根据队伍的最大人数查询
            Integer maxNum = teamQuery.getMaxNum();
            if (maxNum != null && maxNum > 0) {
                queryWrapper.eq("maxNum", maxNum);
            }
            // 根据队伍创建人来查询
            Long userId = teamQuery.getUserId();
            if (userId != null && userId > 0) {
                queryWrapper.eq("userId", userId);
            }
            // 根据队伍状态查询
            Integer status = teamQuery.getStatus();
            TeamStatusEnum teamStatusEnum = TeamStatusEnum.of(status);
            if (teamStatusEnum == null) {
                teamStatusEnum = TeamStatusEnum.PUBLIC;
            }
            if (!is_admin && teamStatusEnum.equals(TeamStatusEnum.PRIVATE)) {
                throw new BusinessException(ErrorCode.NO_AUTH);
            }
            queryWrapper.eq("status", teamStatusEnum.getValue());

        }
        // 不展示已经过期的队伍
        queryWrapper.and(qw -> qw.gt("expireTime", new Date()).or().isNull("expireTime"));
        List<Team> teamList = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(teamList)) {
            return new ArrayList<>();
        }
        // 队伍-用户 信息列表
        List<TeamUserVO> teamUserVOList = new ArrayList<>();
        // 关联查询用户信息
        for (Team team : teamList) {
            // 队伍信息脱敏
            TeamUserVO teamUserVO = new TeamUserVO();
            BeanUtils.copyProperties(team, teamUserVO);
            // 得到队伍创建人的 id
            Long userId = team.getUserId();
            if (userId == null) continue;
            // 根据创建人的 id 查询用户信息
            User user = userService.getById(userId);
            // 用户信息脱敏
            if (user != null) {
                UserVO userVO = new UserVO();
                BeanUtils.copyProperties(user, userVO);
                teamUserVO.setCreateUser(userVO);
            }
            teamUserVOList.add(teamUserVO);
        }
        return teamUserVOList;
    }

    @Override
    public boolean updateTeam(TeamUpdateRequest teamUpdateRequest, User loginUser) {
        if (teamUpdateRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long id = teamUpdateRequest.getId();
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Team oldTeam = this.getById(id);
        if (oldTeam == null) {
            throw new BusinessException(ErrorCode.NULL_ERROR, "队伍不存在");
        }
        // 只有队伍创建者能修改队伍信息
        if (!oldTeam.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH);
        }
        // todo 如果传入的新值和旧值一致就不用更新了
        // 如果把队伍修改成加密状态需要设置密码
        TeamStatusEnum teamStatus = TeamStatusEnum.of(teamUpdateRequest.getStatus());
        if (teamStatus.equals(TeamStatusEnum.SECRET)) {
            if (StringUtils.isBlank(teamUpdateRequest.getPassword()))
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "私密队伍必须设置密码");
        }
        Team team = new Team();
        BeanUtils.copyProperties(teamUpdateRequest, team);
        return this.updateById(team);
    }

    @Override
    public boolean joinTeam(TeamJoinRequest teamJoinRequest, User loginUser) {
        if (teamJoinRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long teamId = teamJoinRequest.getTeamId();
        if (teamId == null || teamId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long userId = loginUser.getId();
        QueryWrapper<UserTeam> userTeamQueryWrapper = new QueryWrapper<>();
        userTeamQueryWrapper.eq("userId", userId);
        // 防止同一个用户多次加入同一个队伍
        RLock lock = redissonClient.getLock("youyue:join_team");
        try {
            // 只有一个线程能获取到锁
            while (true) {
                if (lock.tryLock(0, -1, TimeUnit.MILLISECONDS)) {
                    // 查询用户已经加入的队伍数量
                    long hasJoinNum = userTeamService.count(userTeamQueryWrapper);
                    // 用户最多只能加入 5 个队伍
                    if (hasJoinNum >= 5) {
                        throw new BusinessException(ErrorCode.PARAMS_ERROR, "最多只能加入 5 个队伍");
                    }
                    // 获取到当前的队伍信息
                    Team team = this.getById(teamId);
                    if (team == null) {
                        throw new BusinessException(ErrorCode.NULL_ERROR, "队伍不存在");
                    }
                    // 判断队伍是否已经过期
                    if (team.getExpireTime() != null && team.getExpireTime().before(new Date())) {
                        throw new BusinessException(ErrorCode.PARAMS_ERROR, "队伍已过期");
                    }
                    // 判断队伍是否为加密状态
                    if (team.getStatus().equals(TeamStatusEnum.SECRET.getValue())) {
                        // 如果是加密状态需要判断密码是否正确
                        String password = teamJoinRequest.getPassword();
                        if (StringUtils.isBlank(password) || !password.equals(team.getPassword()))
                            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码错误");
                    }
                    // 不能加入私有队伍
                    if (team.getStatus().equals(TeamStatusEnum.PRIVATE.getValue())) {
                        throw new BusinessException(ErrorCode.NO_AUTH, "私有队伍禁止加入");
                    }
                    // 统计队伍中已经加入的人数
                    userTeamQueryWrapper = new QueryWrapper<>();
                    userTeamQueryWrapper.eq("teamId", teamId);
                    long teamHasUserNum = userTeamService.count(userTeamQueryWrapper);
                    // 判断队伍是否已满
                    if (teamHasUserNum >= team.getMaxNum()) {
                        throw new BusinessException(ErrorCode.PARAMS_ERROR, "队伍已满");
                    }
                    // 不能重复加入已经加入的队伍
                    userTeamQueryWrapper = new QueryWrapper<>();
                    userTeamQueryWrapper.eq("userId", userId);
                    userTeamQueryWrapper.eq("teamId", teamId);
                    long hasJoinThisTeam = userTeamService.count(userTeamQueryWrapper);
                    if (hasJoinThisTeam > 0) {
                        throw new BusinessException(ErrorCode.PARAMS_ERROR, "您已经在该队伍中");
                    }
                    // todo 不能加入自己创建的队伍（仔细思考，如果创建人退出了，队长是否顺位）
                    // 更新用户-队伍关联关系表
                    UserTeam userTeam = new UserTeam();
                    userTeam.setUserId(userId);
                    userTeam.setTeamId(teamId);
                    userTeam.setJoinTime(new Date());
                    return userTeamService.save(userTeam);
                }
            }
        } catch (InterruptedException e) {
            return false;
        } finally {
            // 只能释放自己的锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean quitTeam(TeamQuitRequest teamQuitRequest, User loginUser) {
        if (teamQuitRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long teamId = teamQuitRequest.getTeamId();
        if (teamId == null || teamId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Team team = this.getById(teamId);
        if (team == null) {
            throw new BusinessException(ErrorCode.NULL_ERROR, "队伍不存在");
        }
        // 查询用户是否已经加入该队伍
        Long userId = loginUser.getId();
        QueryWrapper<UserTeam> hasJoinQueryWrapper = new QueryWrapper<>();
        hasJoinQueryWrapper.eq("userId", userId);
        hasJoinQueryWrapper.eq("teamId", teamId);
        long hasJoinThisTeam = userTeamService.count(hasJoinQueryWrapper);
        if (hasJoinThisTeam == 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "未加入该队伍");
        }
        // 统计队伍中已经加入的人数
        QueryWrapper<UserTeam> userTeamQueryWrapper = new QueryWrapper<>();
        userTeamQueryWrapper.eq("teamId", teamId);
        long teamHasUserNum = userTeamService.count(userTeamQueryWrapper);
        // 如果队伍中只剩下一个人，则解散队伍
        if (teamHasUserNum == 1) {
            // 删除队伍
            this.removeById(teamId);
        } else {
            // 如果队伍中还有其他人，判断是不是队长
            if (team.getUserId().equals(userId)) {
                // 如果是队长，则将队长转让给最早加入队伍的用户
                userTeamQueryWrapper = new QueryWrapper<>();
                userTeamQueryWrapper.eq("teamId", teamId);
                userTeamQueryWrapper.orderByAsc("joinTime");
                // 只取两条数据就够了
                userTeamQueryWrapper.last("limit 2");
                List<UserTeam> userTeamList = userTeamService.list(userTeamQueryWrapper);
                if (CollectionUtils.isEmpty(userTeamList) || userTeamList.size() < 2) {
                    throw new BusinessException(ErrorCode.SYSTEM_ERROR);
                }
                // 获取到最早加入队伍的用户 id
                UserTeam nextUserTeam = userTeamList.get(1);
                Long nextLeaderId = nextUserTeam.getUserId();
                // 更新当前队伍的队长
                Team updateTeam = new Team();
                // 更新队伍的主键就是当前队伍的主键
                updateTeam.setId(teamId);
                updateTeam.setUserId(nextLeaderId);
                boolean result = this.updateById(updateTeam);
                if (!result) {
                    throw new BusinessException(ErrorCode.SYSTEM_ERROR, "更新队伍队长失败");
                }
            }
        }
        // 最后删除当前用户和队伍的关联关系
        return userTeamService.remove(hasJoinQueryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTeam(Long id, User loginUser) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 校验队伍是否存在
        Team team = this.getById(id);
        if (team == null) {
            throw new BusinessException(ErrorCode.NULL_ERROR, "队伍不存在");
        }
        Long teamId = team.getId();
        // 校验是否为队伍的队长
        if (!team.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH, "无权限操作");
        }
        // 移除队伍的所有关联信息
        QueryWrapper<UserTeam> userTeamQueryWrapper = new QueryWrapper<>();
        userTeamQueryWrapper.eq("teamId", teamId);
        boolean result = userTeamService.remove(userTeamQueryWrapper);
        if (!result) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "删除队伍关联信息失败");
        }
        // 删除队伍
        return this.removeById(id);
    }

    @Override
    public List<TeamUserVO> getJoinTeams(TeamQuery teamQuery, User loginUser) {
        if (teamQuery == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long userId = loginUser.getId();
        QueryWrapper<UserTeam> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId);
        List<UserTeam> userTeamList = userTeamService.list(queryWrapper);
        if (CollectionUtils.isEmpty(userTeamList)) {
            return Collections.emptyList();
        }
        // 获取用户所加入所有队伍的 id
        List<Long> teamIdList = userTeamList.stream().map(UserTeam::getTeamId).collect(Collectors.toList());
        teamQuery.setIdList(teamIdList);
        return this.listTeams(teamQuery, true);
    }
}




