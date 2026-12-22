package ${packageName}.mapperstruct;

import ${packageName}.entity.${className};
import ${packageName}.model.dto.${className}DTO;
import ${packageName}.model.edit.${className}Edit;
import ${packageName}.model.request.${className}Request;
import ${packageName}.model.vo.${className}Vo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * ${functionName}对象转换
 *
 * @author ${author}
 */
@Mapper
public interface ${className}StructMapper {

    ${className}StructMapper INSTANCE = Mappers.getMapper(${className}StructMapper.class);

    ${className} dto2Entity(${className}DTO dto);

    ${className}DTO entity2Dto(${className} entity);

    ${className}DTO request2Dto(${className}Request request);

    ${className}DTO edit2Dto(${className}Edit edit);

    ${className}Vo dto2Vo(${className}DTO dto);
}
