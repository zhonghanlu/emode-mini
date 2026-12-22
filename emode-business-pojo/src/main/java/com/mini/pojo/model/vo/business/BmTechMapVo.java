package com.mini.pojo.model.vo.business;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/6/19 17:00
 */
@Data
@EqualsAndHashCode(callSuper = false)
//@JsonDeserialize(using = BmTechMapDeserializer.class)
public class BmTechMapVo {

    @Schema(title = "文章id")
    private String articleId;

    @Schema(title = "标题")
    private String title;

    @Schema(title = "作者")
    private String author;

    @Schema(title = "摘要")
    private String digest;

    @Schema(title = "跳转地址")
    private String url;

    @Schema(title = "缩略图")
    private String thumbUrl;

    @Schema(title = "创建时间")
    private Long createTime;

    /**
     * {
     *     "item": [
     *         {
     *             "article_id": "8wqwrqYslB-tr088ocWvCkAWuf9Qi9RtjIEDm9_Q1yV77EiWAXq4qkTLIiHUMaUG",
     *             "content": {
     *                 "news_item": [
     *                     {
     *                         "title": "python小游戏（猜数字）",
     *                         "author": "",
     *                         "digest": "猜数字小游戏是一款经典的互动型益智游戏，通常由系统随机生成一个目标数字，玩家通过输入猜测的数字，系统根据猜测结",
     *                         "content_source_url": "",
     *                         "thumb_media_id": "",
     *                         "show_cover_pic": 0,
     *                         "url": "http://mp.weixin.qq.com/s?__biz=Mzk2OTEwNDc5Ng==&mid=2247483676&idx=1&sn=f8809cc4561fc46e65b34f3b9ae34a6c&chksm=c4ad0deff3da84f93fe876ebb89b2ab932d197bee827478384aef70c8fc5a42703a0c76f83fc#rd",
     *                         "thumb_url": "https://mmbiz.qpic.cn/sz_mmbiz_jpg/u9e2E3MibYHiciaic7ow6XL1PQ233zrU3Sjrseic7gfe5ag2DJCUma1XKnxHa7lFLv3vp9wr5s88w2IyL2NZktJ18ug/0?wx_fmt=jpeg",
     *                         "need_open_comment": 1,
     *                         "only_fans_can_comment": 0,
     *                         "is_deleted": false
     *                     }
     *                 ],
     *                 "create_time": 1750321768,
     *                 "update_time": 1750321787
     *             },
     *             "update_time": 1750321787
     *         }
     *     ],
     *     "total_count": 2,
     *     "item_count": 1
     * }
     */
}
