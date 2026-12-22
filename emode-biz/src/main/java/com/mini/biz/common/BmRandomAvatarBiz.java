package com.mini.biz.common;

import com.mini.common.config.properties.AvatarDefaultProperties;
import com.mini.file.model.dto.SysFileDTO;
import com.mini.file.service.ISysFileService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author zhl
 * @create 2026/1/7 16:14
 */
@Component
@RequiredArgsConstructor
public class BmRandomAvatarBiz {

    private final AvatarDefaultProperties avatarDefaultProperties;

    private final ISysFileService sysFileService;

    private final Map<Integer, SysFileDTO> AVATAR_MAP = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        Long[] defaultAvatars = avatarDefaultProperties.getDefaultAvatars();
        List<SysFileDTO> sysFileDTOList = sysFileService.selectBydIdList(Arrays.asList(defaultAvatars));
        if (CollectionUtils.isNotEmpty(sysFileDTOList)) {
            for (int i = 0; i < sysFileDTOList.size(); i++) {
                SysFileDTO sysFileDTO = sysFileDTOList.get(i);
                AVATAR_MAP.put(i, sysFileDTO);
            }
        }
    }

    public SysFileDTO getRandomAvatar() {
        if (AVATAR_MAP.isEmpty()) {
            return null;
        }
        int randomIndex = new Random().nextInt(AVATAR_MAP.size());
        return AVATAR_MAP.get(randomIndex);
    }

    @PreDestroy
    public void destroy() {
        AVATAR_MAP.clear();
    }

}
