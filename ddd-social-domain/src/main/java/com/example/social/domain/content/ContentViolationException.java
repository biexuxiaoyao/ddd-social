package com.example.social.domain.content;

import com.example.social.domain.shared.DomainException;

/** 内容违规异常（审核未通过）。 */
public class ContentViolationException extends DomainException {

    public ContentViolationException(String reason) {
        super("内容审核未通过: " + reason);
    }
}
