package com.campus.audit.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.campus.audit.entity.LogLogin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 登录日志Mapper接口
 * 提供登录日志的数据访问功能
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Mapper
public interface LogLoginMapper extends BaseMapper<LogLogin> {

    /**
     * 分页查询登录日志（带复杂条件）
     * 
     * @param page 分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    IPage<LogLogin> selectPageWithCondition(IPage<LogLogin> page,
                                              @Param(Constants.WRAPPER) Wrapper<LogLogin> queryWrapper);

    /**
     * 统计指定时间段内的登录失败次数
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 失败次数
     */
    @Select("SELECT COUNT(*) FROM log_login " +
            "WHERE user_id = #{userId} " +
            "AND login_type = 1 " +
            "AND login_status = 0 " +
            "AND login_time >= #{startTime} " +
            "AND login_time <= #{endTime}")
    Long countFailedLogin(@Param("userId") Long userId,
                           @Param("startTime") LocalDateTime startTime,
                           @Param("endTime") LocalDateTime endTime);

    /**
     * 统计用户异常登录次数
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 异常次数
     */
    @Select("SELECT COUNT(*) FROM log_login " +
            "WHERE user_id = #{userId} " +
            "AND is_abnormal = 1 " +
            "AND login_time >= #{startTime} " +
            "AND login_time <= #{endTime}")
    Long countAbnormalLogin(@Param("userId") Long userId,
                              @Param("startTime") LocalDateTime startTime,
                              @Param("endTime") LocalDateTime endTime);

    /**
     * 按日期统计登录趋势
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT " +
            "DATE(login_time) as date, " +
            "SUM(CASE WHEN login_type = 1 THEN 1 ELSE 0 END) as loginCount, " +
            "SUM(CASE WHEN login_type = 2 THEN 1 ELSE 0 END) as logoutCount, " +
            "SUM(CASE WHEN login_type = 1 AND login_status = 1 THEN 1 ELSE 0 END) as successCount, " +
            "SUM(CASE WHEN login_type = 1 AND login_status = 0 THEN 1 ELSE 0 END) as failCount " +
            "FROM log_login " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND login_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND login_time &lt;= #{endTime}</if>" +
            "GROUP BY DATE(login_time) " +
            "ORDER BY date ASC" +
            "</script>")
    List<Map<String, Object>> selectLoginTrend(@Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);

    /**
     * 按小时统计登录分布
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT " +
            "HOUR(login_time) as hour, " +
            "COUNT(*) as count " +
            "FROM log_login " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND login_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND login_time &lt;= #{endTime}</if>" +
            "AND login_type = 1 " +
            "GROUP BY HOUR(login_time) " +
            "ORDER BY hour ASC" +
            "</script>")
    List<Map<String, Object>> selectLoginByHour(@Param("startTime") LocalDateTime startTime,
                                                   @Param("endTime") LocalDateTime endTime);

    /**
     * 统计风险等级分布
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT " +
            "risk_level as level, " +
            "COUNT(*) as count " +
            "FROM log_login " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND login_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND login_time &lt;= #{endTime}</if>" +
            "GROUP BY risk_level " +
            "ORDER BY level ASC" +
            "</script>")
    List<Map<String, Object>> countByRiskLevel(@Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);

    /**
     * 统计异常类型分布
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT " +
            "abnormal_type as type, " +
            "COUNT(*) as count " +
            "FROM log_login " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND login_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND login_time &lt;= #{endTime}</if>" +
            "AND is_abnormal = 1 " +
            "AND abnormal_type IS NOT NULL " +
            "GROUP BY abnormal_type " +
            "ORDER BY count DESC" +
            "</script>")
    List<Map<String, Object>> countByAbnormalType(@Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);

    /**
     * 统计活跃用户（登录次数排行
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param limit 返回数量限制
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT " +
            "username, " +
            "COUNT(*) as loginCount " +
            "FROM log_login " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND login_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND login_time &lt;= #{endTime}</if>" +
            "AND login_type = 1 " +
            "AND login_status = 1 " +
            "AND username IS NOT NULL " +
            "GROUP BY username " +
            "ORDER BY loginCount DESC " +
            "LIMIT #{limit}" +
            "</script>")
    List<Map<String, Object>> selectActiveUsers(@Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime,
                                             @Param("limit") int limit);

    /**
     * 统计登录成功率
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT " +
            "SUM(CASE WHEN login_type = 1 THEN 1 ELSE 0 END) as totalLogin, " +
            "SUM(CASE WHEN login_type = 1 AND login_status = 1 THEN 1 ELSE 0 END) as successLogin, " +
            "SUM(CASE WHEN login_type = 1 AND login_status = 0 THEN 1 ELSE 0 END) as failLogin " +
            "FROM log_login " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND login_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND login_time &lt;= #{endTime}</if>" +
            "</script>")
    Map<String, Object> countLoginStatistics(@Param("startTime") LocalDateTime startTime,
                                                 @Param("endTime") LocalDateTime endTime);

    /**
     * 查询需要归档的日志ID列表
     * 
     * @param retentionDays 保留天数
     * @param limit 批量大小
     * @return 日志ID列表
     */
    @Select("SELECT id FROM log_login " +
            "WHERE is_archived = 0 " +
            "AND login_time < DATE_SUB(NOW(), INTERVAL #{retentionDays} DAY) " +
            "ORDER BY login_time ASC " +
            "LIMIT #{limit}")
    List<Long> selectIdsForArchive(@Param("retentionDays") int retentionDays,
                                        @Param("limit") int limit);

    /**
     * 批量更新归档状态
     * 
     * @param ids 日志ID列表
     * @return 更新数量
     */
    int updateArchivedBatch(@Param("ids") List<Long> ids);

    /**
     * 统计设备类型分布
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT " +
            "device_type as deviceType, " +
            "COUNT(*) as count " +
            "FROM log_login " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND login_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND login_time &lt;= #{endTime}</if>" +
            "AND device_type IS NOT NULL " +
            "GROUP BY device_type " +
            "ORDER BY count DESC" +
            "</script>")
    List<Map<String, Object>> countByDeviceType(@Param("startTime") LocalDateTime startTime,
                                                     @Param("endTime") LocalDateTime endTime);

    /**
     * 统计浏览器分布
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT " +
            "browser, " +
            "COUNT(*) as count " +
            "FROM log_login " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND login_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND login_time &lt;= #{endTime}</if>" +
            "AND browser IS NOT NULL " +
            "GROUP BY browser " +
            "ORDER BY count DESC " +
            "LIMIT 10" +
            "</script>")
    List<Map<String, Object>> countByBrowser(@Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);
}
