package com.example.social.infrastructure.persistence.converter;

import com.example.social.domain.feed.InboxItem;
import com.example.social.infrastructure.persistence.po.InboxPO;

/** 收件箱投影 ↔ PO。 */
public final class InboxConverter {

    private InboxConverter() {
    }

    public static InboxPO toPO(InboxItem item) {
        InboxPO po = new InboxPO();
        po.setInboxKey(item.getId());
        po.setOwnerUserId(item.getOwnerUserId());
        po.setPostId(item.getPostId());
        po.setAuthorId(item.getAuthorId());
        po.setScore(item.getScore());
        po.setCreatedAt(item.getCreatedAt());
        return po;
    }

    public static InboxItem toDomain(InboxPO po) {
        return InboxItem.reconstitute(po.getOwnerUserId(), po.getPostId(), po.getAuthorId(),
                po.getScore(), po.getCreatedAt());
    }
}
