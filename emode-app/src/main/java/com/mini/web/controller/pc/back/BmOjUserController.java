package com.mini.web.controller.pc.back;


import com.mini.biz.pc.BmOjUserBiz;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 学生OJ账户操作 前端控制器
 * </p>
 *
 * @author zhl
 * @since 2025-04-24
 */
@Tag(name = "学生OJ账户操作", description = "学生OJ账户操作")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-user")
public class BmOjUserController {

    private final BmOjUserBiz bmOjUserBiz;

}
