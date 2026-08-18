package com.yljn.business.safety;

import com.yljn.common.core.exception.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;

/**
 * 用户生成内容安全校验。
 */
@Service
public class ContentSafetyService {

    @Value("${yljn.content-safety.enabled:true}")
    private boolean enabled;

    @Value("${yljn.content-safety.blocked-words:}")
    private String blockedWords;

    public void check(String scene, String... values) {
        if (!enabled || values == null) {
            return;
        }
        List<String> words = parseWords();
        if (words.isEmpty()) {
            return;
        }
        for (String value : values) {
            if (!StringUtils.hasText(value)) {
                continue;
            }
            String normalized = normalize(value);
            for (String word : words) {
                if (normalized.contains(normalize(word))) {
                    throw new BizException(scene + "包含平台禁止内容，请修改后再提交");
                }
            }
        }
    }

    public void checkList(String scene, List<String> values) {
        if (values == null || values.isEmpty()) {
            return;
        }
        check(scene, values.toArray(new String[0]));
    }

    private List<String> parseWords() {
        if (!StringUtils.hasText(blockedWords)) {
            return List.of();
        }
        return Arrays.stream(blockedWords.split("[,，\\n\\r]+"))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }

    private String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFKC)
                .toLowerCase()
                .replaceAll("\\s+", "");
    }
}
