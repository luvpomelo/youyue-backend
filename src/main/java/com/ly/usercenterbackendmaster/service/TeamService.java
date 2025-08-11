package com.ly.usercenterbackendmaster.service;

import com.ly.usercenterbackendmaster.model.domain.Team;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ly.usercenterbackendmaster.model.domain.User;
import com.ly.usercenterbackendmaster.model.dto.TeamQuery;
import com.ly.usercenterbackendmaster.model.request.TeamJoinRequest;
import com.ly.usercenterbackendmaster.model.request.TeamQuitRequest;
import com.ly.usercenterbackendmaster.model.request.TeamUpdateRequest;
import com.ly.usercenterbackendmaster.model.vo.TeamUserVO;

import java.util.List;

/**
* @author luvpomelo
* @description 针对表【team(队伍表)】的数据库操作Service
* @createDate 2025-07-11 17:08:47
*/
public interface TeamService extends IService<Team> {

    /**
     * 创建队伍
     * @param team
     * @param loginUser
     * @return
     */
    long addTeam(Team team, User loginUser);

    /**
     * 查询队伍列表
     * @param teamQuery
     * @param is_admin
     * @return
     */
    List<TeamUserVO> listTeams(TeamQuery teamQuery, boolean is_admin);

    /**
     * 更新队伍
     * @param teamUpdateRequest
     * @param loginUser
     * @return
     */
    boolean updateTeam(TeamUpdateRequest teamUpdateRequest, User loginUser);

    /**
     * 加入队伍
     * @param teamJoinRequest
     * @param loginUser
     * @return
     */
    boolean joinTeam(TeamJoinRequest teamJoinRequest, User loginUser);

    /**
     * 退出队伍
     * @param teamQuitRequest
     * @param loginUser
     * @return
     */
    boolean quitTeam(TeamQuitRequest teamQuitRequest, User loginUser);

    /**
     * 解散队伍
     * @param id
     * @param loginUser
     * @return
     */
    boolean deleteTeam(Long id, User loginUser);

    /**
     * 获取用户加入的队伍列表
     * @param teamQuery
     * @param loginUser
     * @return
     */
    List<TeamUserVO> getJoinTeams(TeamQuery teamQuery, User loginUser);
}
