package com.emode.gen.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.gen.model.dto.GenColumnDTO;
import com.emode.gen.model.dto.GenTableDTO;
import com.emode.gen.model.query.GenTableQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 数据库元数据查询 Mapper
 */
@Mapper
public interface GenTableMapper {

    /**
     * 分页查询当前库中的表
     */
    @Select("<script>" +
            "SELECT table_name, table_comment, engine, create_time, update_time " +
            "FROM information_schema.tables " +
            "WHERE table_schema = (SELECT DATABASE()) AND table_type = 'BASE TABLE' " +
            "<if test=\"query.tableName != null and query.tableName != ''\">" +
            "AND table_name LIKE CONCAT('%', #{query.tableName}, '%') " +
            "</if>" +
            "<if test=\"query.tableComment != null and query.tableComment != ''\">" +
            "AND table_comment LIKE CONCAT('%', #{query.tableComment}, '%') " +
            "</if>" +
            "ORDER BY create_time DESC, table_name ASC" +
            "</script>")
    IPage<GenTableDTO> selectTablePage(@Param("query") GenTableQuery query, IPage<GenTableDTO> page);

    /**
     * 查询单张表信息
     */
    @Select("SELECT table_name, table_comment, engine, create_time, update_time " +
            "FROM information_schema.tables " +
            "WHERE table_schema = (SELECT DATABASE()) AND table_name = #{tableName} " +
            "LIMIT 1")
    GenTableDTO selectTable(@Param("tableName") String tableName);

    /**
     * 查询表字段信息
     */
    @Select("SELECT column_name, column_comment, column_type, data_type, column_key, is_nullable, " +
            "column_default, extra, ordinal_position, character_maximum_length, numeric_precision, numeric_scale " +
            "FROM information_schema.columns " +
            "WHERE table_schema = (SELECT DATABASE()) AND table_name = #{tableName} " +
            "ORDER BY ordinal_position ASC")
    List<GenColumnDTO> selectColumns(@Param("tableName") String tableName);
}
