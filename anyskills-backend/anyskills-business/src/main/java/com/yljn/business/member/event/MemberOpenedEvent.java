package com.yljn.business.member.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 用户开通会员事件。
 */
@Getter
public class MemberOpenedEvent extends ApplicationEvent {

    private final Long userId;

    private final Integer memberLevel;

    public MemberOpenedEvent(Object source, Long userId, Integer memberLevel) {
        super(source);
        this.userId = userId;
        this.memberLevel = memberLevel;
    }
}
