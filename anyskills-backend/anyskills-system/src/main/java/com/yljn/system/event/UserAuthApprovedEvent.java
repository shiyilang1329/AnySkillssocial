package com.yljn.system.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 用户认证审核通过事件。
 */
@Getter
public class UserAuthApprovedEvent extends ApplicationEvent {

    private final Long userId;

    private final Long authId;

    private final Integer authType;

    public UserAuthApprovedEvent(Object source, Long userId, Long authId, Integer authType) {
        super(source);
        this.userId = userId;
        this.authId = authId;
        this.authType = authType;
    }
}
