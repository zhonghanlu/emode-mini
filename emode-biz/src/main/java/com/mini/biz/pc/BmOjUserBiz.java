package com.mini.biz.pc;

import com.mini.pc.service.BmOjUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author zhl
 * @create 2025/4/24 14:53
 */
@Component
@RequiredArgsConstructor
public class BmOjUserBiz {

    private final BmOjUserService bmOjUserService;

}
