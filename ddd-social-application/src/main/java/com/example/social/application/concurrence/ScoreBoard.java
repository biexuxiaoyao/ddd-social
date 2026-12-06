package com.example.social.application.concurrence;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * 计分板（迷你 ZSet）——热榜的内存实现。
 *
 * JUC 知识点：ConcurrentSkipListMap（跳表）——并发有序结构，
 * 范围查询/头尾查询 O(log n)，替代 TreeMap+CAS 的组合拳。
 * 结构：board（score→members 倒序跳表）+ scores（member→score 索引）双写；
 * 单 key 并发加分会丢失更新——生产用 Redis ZINCRBY（原子），本实现教学演示。
 * （分布式锁保护"榜单重算"，见 README 高并发章节。）
 */
public class ScoreBoard {

    public record BoardEntry(String member, long score) {
    }

    private final ConcurrentSkipListMap<Long, Set<String>> board =
            new ConcurrentSkipListMap<>(Comparator.reverseOrder());
    private final ConcurrentHashMap<String, Long> scores = new ConcurrentHashMap<>();

    public void addScore(String member, long delta) {
        scores.compute(member, (k, old) -> {
            long oldScore = old == null ? 0 : old;
            long newScore = oldScore + delta;
            removeFromBoard(member, oldScore);
            board.computeIfAbsent(newScore, s -> ConcurrentHashMap.newKeySet()).add(member);
            return newScore;
        });
    }

    /** 衰减重算（热榜定时归一化：老内容降权）。 */
    public void rebaseline(String member, long newScore) {
        Long old = scores.put(member, newScore);
        if (old != null) {
            removeFromBoard(member, old);
        }
        board.computeIfAbsent(newScore, s -> ConcurrentHashMap.newKeySet()).add(member);
    }

    public long scoreOf(String member) {
        return scores.getOrDefault(member, 0L);
    }

    public List<BoardEntry> topN(int n) {
        List<BoardEntry> result = new ArrayList<>();
        for (Map.Entry<Long, Set<String>> entry : board.entrySet()) {
            for (String member : entry.getValue()) {
                if (result.size() >= n) {
                    return result;
                }
                result.add(new BoardEntry(member, entry.getKey()));
            }
        }
        return result;
    }

    public int size() {
        return scores.size();
    }

    private void removeFromBoard(String member, long score) {
        Set<String> members = board.get(score);
        if (members != null) {
            members.remove(member);
            if (members.isEmpty()) {
                board.remove(score, members);
            }
        }
    }
}
