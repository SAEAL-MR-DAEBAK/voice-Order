package com.saeal.MrDaebackService.voiceOrder.service;

import com.saeal.MrDaebackService.dinner.dto.response.DinnerResponseDto;
import com.saeal.MrDaebackService.dinner.service.DinnerService;
import com.saeal.MrDaebackService.servingStyle.dto.response.ServingStyleResponseDto;
import com.saeal.MrDaebackService.servingStyle.service.ServingStyleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 메뉴/스타일 이름 매칭 서비스
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MenuMatcher {

    private final DinnerService dinnerService;
    private final ServingStyleService servingStyleService;

    // 캐시
    private List<DinnerResponseDto> cachedDinners;
    private List<ServingStyleResponseDto> cachedStyles;

    /**
     * 캐시 로드
     */
    public void loadCache() {
        if (cachedDinners == null) {
            cachedDinners = dinnerService.getAllDinners();
        }
        if (cachedStyles == null) {
            cachedStyles = servingStyleService.getAllServingStyles();
        }
    }

    /**
     * 메뉴 이름으로 Dinner 찾기
     */
    public Optional<DinnerResponseDto> findDinnerByName(String menuName) {
        loadCache();
        if (menuName == null) return Optional.empty();

        return cachedDinners.stream()
                .filter(d -> d.isActive() && d.getDinnerName().equalsIgnoreCase(menuName.trim()))
                .findFirst();
    }

    /**
     * 스타일 이름으로 ServingStyle 찾기
     */
    public Optional<ServingStyleResponseDto> findStyleByName(String styleName) {
        loadCache();
        if (styleName == null) return Optional.empty();

        return cachedStyles.stream()
                .filter(s -> s.isActive() && s.getStyleName().equalsIgnoreCase(styleName.trim()))
                .findFirst();
    }

    /**
     * 활성 메뉴 목록 (프롬프트용)
     */
    public String getMenuListForPrompt() {
        loadCache();
        return cachedDinners.stream()
                .filter(DinnerResponseDto::isActive)
                .map(d -> String.format("- %s (%d원): %s",
                        d.getDinnerName(),
                        d.getBasePrice().intValue(),
                        d.getDescription() != null ? d.getDescription() : ""))
                .collect(Collectors.joining("\n"));
    }

    /**
     * 활성 스타일 목록 (프롬프트용)
     */
    public String getStyleListForPrompt() {
        loadCache();
        return cachedStyles.stream()
                .filter(ServingStyleResponseDto::isActive)
                .map(s -> String.format("- %s (+%d원)",
                        s.getStyleName(),
                        s.getExtraPrice().intValue()))
                .collect(Collectors.joining("\n"));
    }

    /**
     * 두 메뉴 이름이 매칭되는지 확인 (대소문자 무시, 부분 매칭)
     */
    public boolean isMatchingMenu(String dinnerName, String inputName) {
        if (dinnerName == null || inputName == null) return false;
        String d = dinnerName.toLowerCase().trim();
        String i = inputName.toLowerCase().trim();
        return d.equals(i) || d.contains(i) || i.contains(d);
    }
}
