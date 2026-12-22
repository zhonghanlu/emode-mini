package ${packageName}.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import ${packageName}.model.dto.${className}DTO;
import ${packageName}.model.query.${className}Query;

/**
 * ${functionName}服务接口
 *
 * @author ${author}
 */
public interface I${className}Service {

    /**
     * 新增
     */
    void insert(${className}DTO dto);

    /**
     * 修改
     */
    void update(${className}DTO dto);

    /**
     * 逻辑删除
     */
    void del(long id);

    /**
     * 分页查询
     */
    IPage<${className}DTO> selectPage(${className}Query query);

    /**
     * 详情
     */
    ${className}DTO getById(long id);
}
