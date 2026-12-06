package com.example.social.domain.shared.model;

import com.example.social.domain.shared.DomainException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 值对象单元测试——纯领域测试，不需要 Spring 容器。
 */
class MoneyTest {

    @Test
    void 值对象按属性值判等_与标度无关() {
        assertEquals(Money.ofYuan("10.00"), Money.ofYuan("10.0"));
        assertEquals(Money.ofYuan("10.00").hashCode(), Money.ofYuan("10.0").hashCode());
    }

    @Test
    void 加法与乘法() {
        assertEquals(Money.ofYuan("6098.00"), Money.ofYuan("5999.00").add(Money.ofYuan("99.00")));
        assertEquals(Money.ofYuan("297.00"), Money.ofYuan("99.00").multiply(3));
    }

    @Test
    void 不允许负金额() {
        assertThrows(DomainException.class, () -> Money.ofYuan("-1"));
    }
}
