package com.mini.manager.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.org.BmStudent;
import com.mini.pojo.model.dto.org.BmStudentDTO;
import com.mini.pojo.model.query.org.BmStudentQuery;
import com.mini.pojo.model.vo.operate.BmCourseStudentVo;
import com.mini.pojo.model.vo.org.BmStuClassTypeHourVo;
import com.mini.pojo.model.vo.org.BmStudentPatInfoVo;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 学生表 服务类
 * </p>
 *
 * @author zhl
 * @since 2024-11-15
 */
public interface BmStudentService extends IService<BmStudent> {

    /**
     * 增
     */
    BmStudentDTO add(BmStudentDTO dto);

    /**
     * 删
     */
    void del(long id);

    /**
     * 改
     */
    void update(BmStudentDTO dto);

    /**
     * 查
     */
    BmStudentDTO selectById(long id);

    /**
     * 查分页
     */
    IPage<BmStudentDTO> page(BmStudentQuery query);

    /**
     * 根据学生id查询map信息
     */
    Map<Long, BmStudent> selectByIdListForMap(List<Long> stuIdList);

    /**
     * 根据学生id查询家长信息
     */
    BmStudentPatInfoVo searchPatriarchInfo(Long id);

    /**
     * 根据学生id查询对应类型课时数据
     */
    BmStuClassTypeHourVo searchStuClassTypeHour(Long id);

    /**
     * 根据学生id列表查询学生信息
     */
    List<BmStudentDTO> selectByIdListAndOjNo(List<Long> stuIdList);

    /**
     * 批量更新
     */
    void batchUpdate(List<BmStudentDTO> bmStudentDTOList);

    /**
     * 查询学生数量
     */
    Integer selectStuCount();

    /**
     * 查询学生占比
     */
    List<BmCourseStudentVo> selectProportion();

}
