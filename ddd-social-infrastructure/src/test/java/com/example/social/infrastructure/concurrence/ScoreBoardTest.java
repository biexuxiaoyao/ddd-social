package com.example.social.infrastructure.concurrence;

import com.example.social.application.concurrence.ScoreBoard;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 计分板测试：加分数、TopN 排序、衰减重算。 */
class ScoreBoardTest {

    @Test
    void 累计加分与TopN排序() {
        ScoreBoard board = new ScoreBoard();
        board.addScore("P1", 3);
        board.addScore("P1", 5);   // P1 = 8
        board.addScore("P2", 10);  // P2 = 10
        board.addScore("P3", 1);
        List<ScoreBoard.BoardEntry> top = board.topN(2);
        assertEquals("P2", top.get(0).member());
        assertEquals("P1", top.get(1).member());
        assertEquals(10, top.get(0).score());
    }

    @Test
    void 负数分会移除并可能重排() {
        ScoreBoard board = new ScoreBoard();
        board.addScore("P1", 3);
        board.addScore("P1", -3);
        assertEquals(0, board.scoreOf("P1"));
    }

    @Test
    void 衰减重算基线() {
        ScoreBoard board = new ScoreBoard();
        board.addScore("P1", 100);
        board.rebaseline("P1", 50);
        assertEquals(50, board.scoreOf("P1"));
        List<ScoreBoard.BoardEntry> top = board.topN(1);
        assertEquals(50, top.get(0).score());
        assertTrue(true);
    }
}
