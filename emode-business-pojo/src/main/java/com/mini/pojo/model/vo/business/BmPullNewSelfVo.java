package com.mini.pojo.model.vo.business;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author zhl
 * @create 2025/6/20 15:41
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class BmPullNewSelfVo {

    @Schema(title = "当前家长id")
    private Long id;

    @Schema(title = "总拉新金额")
    private Integer totalPullAmount;

    @Schema(title = "总拉新人数")
    private Integer totalPullNum;

    @Schema(title = "拉新记录")
    private IPage<BmPullNewSelfItemVo> bmPullNewSelfItemVoList;

    public BmPullNewSelfVo(Long id, Integer totalPullAmount, Integer totalPullNum) {
        this.id = id;
        this.totalPullAmount = totalPullAmount;
        this.totalPullNum = totalPullNum;
    }
}
