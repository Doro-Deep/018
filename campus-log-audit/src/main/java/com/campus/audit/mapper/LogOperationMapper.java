package com.campus.audit.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.campus.audit.entity.LogOperation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 操作日志Mapper接口
 * 提供操作日志的数据访问功能
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Mapper
public interface LogOperationMapper extends BaseMapper<LogOperation> {

    /**
     * 分页查询操作日志（带复杂条件）
     * 
     * @param page 分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    IPage<LogOperation> selectPageWithCondition(IPage<LogOperation> page, 
                                                   @Param(Constants.WRAPPER) Wrapper<LogOperation> queryWrapper);

    /**
     * 根据时间范围统计操作数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param operationType 操作类型（可选）
     * @return 数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM log_operation " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND operation_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND operation_time &lt;= #{endTime}</if>" +
            "<if test='operationType != null and operationType != \"\"'>AND operation_type = #{operationType}</if>" +
            "</script>")
    Long countByTimeRange(@Param("startTime") LocalDateTime startTime,
                           @Param("endTime") LocalDateTime endTime,
                           @Param("operationType") String operationType);

    /**
     * 按模块统计操作数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    @Select("<script>" +
            "SELECT operation_module, COUNT(*) as count " +
            "FROM log_operation " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND operation_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND operation_time &lt;= #{endTime}</if>" +
            "GROUP BY operation_module " +
            "ORDER BY count DESC" +
            "</script>")
    List<Map<String, Object>> countByModule(@Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime);

    /**
     * 按操作类型统计
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    @Select("<script>" +
            "SELECT operation_type, COUNT(*) as count " +
            "FROM log_operation " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND operation_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND operation_time &lt;= #{endTime}</if>" +
            "GROUP BY operation_type " +
            "ORDER BY count DESC" +
            "</script>")
    List<Map<String, Object>> countByType(@Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime);

    /**
     * 按用户统计操作数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param limit 返回数量限制
     * @return 统计结果列表
     */
    @Select("<script>" +
            "SELECT username, COUNT(*) as count " +
            "FROM log_operation " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND operation_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND operation_time &lt;= #{endTime}</if>" +
            "AND username IS NOT NULL AND username != '' " +
            "GROUP BY username " +
            "ORDER BY count DESC " +
            "LIMIT #{limit}" +
            "</script>")
    List<Map<String, Object>> countByUser(@Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime,
                                            @Param("limit") int limit);

    /**
     * 统计成功/失败操作数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT " +
            "SUM(CASE WHEN operation_status = 1 THEN 1 ELSE 0 END) as successCount, " +
            "SUM(CASE WHEN operation_status = 0 THEN 1 ELSE 0 END) as failCount " +
            "FROM log_operation " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND operation_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND operation_time &lt;= #{endTime}</if>" +
            "</script>")
    Map<String, Object> countByStatus(@Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime);

    /**
     * 统计平均执行耗时
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param operationModule 操作模块（可选）
     * @return 平均耗时（毫秒）
     */
    @Select("<script>" +
            "SELECT AVG(execution_time) as avgTime " +
            "FROM log_operation " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND operation_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND operation_time &lt;= #{endTime}</if>" +
            "<if test='operationModule != null and operationModule != \"\"'>AND operation_module = #{operationModule}</if>" +
            "AND execution_time IS NOT NULL" +
            "</script>")
    Double avgExecutionTime(@Param("startTime") LocalDateTime startTime,
                            @Param("endTime") LocalDateTime endTime,
                            @Param("operationModule") String operationModule);

    /**
     * 查询需要归档的日志ID列表
     * 
     * @param retentionDays 保留天数
     * @param limit 批量大小
     * @return 日志ID列表
     */
    @Select("SELECT id FROM log_operation " +
            "WHERE is_archived = 0 " +
            "AND operation_time < DATE_SUB(NOW(), INTERVAL #{retentionDays} DAY) " +
            "ORDER BY operation_time ASC " +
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
     * 查询热门操作模块（用于报表）
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param topN 前N个
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT operation_module as name, COUNT(*) as value " +
            "FROM log_operation " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND operation_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND operation_time &lt;= #{endTime}</if>" +
            "GROUP BY operation_module " +
            "ORDER BY value DESC " +
            "LIMIT #{topN}" +
            "</script>")
    List<Map<String, Object>> selectTopModules(@Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime,
                                                  @Param("topN") int topN);

    /**
     * 按日期统计操作趋势
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT DATE(operation_time) as date, COUNT(*) as count " +
            "FROM log_operation " +
            "WHERE 1=1 " +
            "<if test='startTime != null'>AND operation_time >= #{startTime}</if>" +
            "<if test='endTime != null'>AND operation_time &lt;= #{endTime}</if>" +
            "GROUP BY DATE(operation_time) " +
            "ORDER BY date ASC" +
            "</script>")
    List<Map<String, Object>> selectTrendByDate(@Param("startTime") LocalDateTime startTime,
                                                   @Param("endTime") LocalDateTime endTime);
}
