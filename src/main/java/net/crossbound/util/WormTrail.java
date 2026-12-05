package net.crossbound.util;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/**
 * 虫形 Boss 的体节轨迹。
 *
 * 思路照抄汇流来世 {@code WormChainTrail}：
 *  1. 每 tick 把头部位置压进一个双端队列（头部没动就不加点）；
 *  2. 头部一次移动太远（传送 / 钻地重定位）时，整条轨迹跟着平移，而不是拉出一条长线；
 *  3. 对折线做 2 次 Chaikin 切角平滑，转角不再是硬折线；
 *  4. 沿平滑后的曲线按「弧长」等距采样，每个采样点的切线用中心差分求；
 *  5. 体节摆到采样点上，朝向 = 切线。
 *
 * 关键点：间距是按弧长算的，所以急转弯时体节不会挤成一团；
 * 切线是逐点变化的，所以相邻体节各转一点点，看起来就是「一节跟着一节转」。
 */
public final class WormTrail {

    /** 一个采样点：体节该待的位置 + 该朝的方向（方向量未归一化） */
    public record Sample(Vec3 position, Vec3 tangent) {
    }

    private static final double EPS = 1.0E-6;
    /** 毁灭者 DestroyerBody: 头部移动 >= 0.15 格（distanceToSqr 0.0225）才压点，站着不动不堆点 */
    private static final double MIN_POINT_DISTANCE_SQR = 0.0225;
    /** 队列硬上限（DestroyerBody.MAX_TRAIL_SAMPLES = 2048） */
    private static final int MAX_TRAIL_SAMPLES = 2048;
    private static final int SMOOTHING_PASSES = 2;

    /** 队首是头部（最新），越往后越靠近尾巴 */
    private final Deque<Vec3> points = new ArrayDeque<>();
    private int seededCount = -1;

    /** 体节数量变了 / 刚生成时调用，下一 tick 会按直线重新铺一遍 */
    public void invalidate() {
        this.points.clear();
        this.seededCount = -1;
    }

    public boolean isEmpty() {
        return this.points.isEmpty();
    }

    /**
     * @param head    本 tick 的头部位置
     * @param count   需要几个采样点（= 体节数量）
     * @param spacing 相邻体节的间距（格）
     * @param backDir 头部朝向的反方向（单位向量），用于首次铺轨迹
     */
    public List<Sample> sample(Vec3 head, int count, double spacing, Vec3 backDir) {
        return this.sample(head, count, spacing, backDir, 0.0D);
    }

    /**
     * @param headGap 头部与第一节之间额外拉开的距离（格），只影响第一节及其后的采样起点
     */
    public List<Sample> sample(Vec3 head, int count, double spacing, Vec3 backDir, double headGap) {
        if (count <= 0) return List.of();
        double step = Math.max(0.05, spacing);

        if (this.points.isEmpty() || this.seededCount != count) {
            this.seed(head, count, step, backDir);
        } else {
            Vec3 first = this.points.peekFirst();
            if (first != null) {
                double sq = first.distanceToSqr(head);
                // 位移过大 = 传送/重定位：整条轨迹平移，避免拉出横跨半张图的长条
                if (sq > Math.max(16.0, step * step * 9.0)) {
                    this.shift(head.subtract(first));
                } else if (sq >= MIN_POINT_DISTANCE_SQR) {
                    this.points.addFirst(head);
                }
            }
        }

        while (this.points.size() > MAX_TRAIL_SAMPLES) this.points.removeLast();
        this.trim(step * (count + 3));

        List<Vec3> curve = this.smooth();
        double half = step * 0.5;
        List<Sample> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double d = i * step + half + Math.max(0.0D, headGap);
            Vec3 pos = sampleDistance(curve, d);
            Vec3 tan = sampleDistance(curve, Math.max(0.0, d - half))
                    .subtract(sampleDistance(curve, d + half));
            out.add(new Sample(pos, tan));
        }
        return out;
    }

    /** 头部自身的切线（头 → 前一个点），用来让头也顺着轨迹摆正 */
    public Vec3 headTangent() {
        Iterator<Vec3> it = this.points.iterator();
        if (!it.hasNext()) return Vec3.ZERO;
        Vec3 head = it.next();
        if (!it.hasNext()) return Vec3.ZERO;
        return head.subtract(it.next());
    }

    private void seed(Vec3 head, int count, double step, Vec3 backDir) {
        this.points.clear();
        Vec3 p = head;
        this.points.addLast(p);
        for (int i = 0; i < count + 2; i++) {
            p = p.add(backDir.scale(step));
            this.points.addLast(p);
        }
        this.seededCount = count;
    }

    private void shift(Vec3 delta) {
        List<Vec3> moved = new ArrayList<>(this.points.size());
        for (Vec3 p : this.points) moved.add(p.add(delta));
        this.points.clear();
        this.points.addAll(moved);
    }

    /** 轨迹只保留够用的长度，防止队列无限增长 */
    private void trim(double maxLen) {
        if (this.points.size() < 3) return;
        List<Vec3> list = new ArrayList<>(this.points);
        double total = 0.0;
        for (int i = 1; i < list.size(); i++) total += list.get(i - 1).distanceTo(list.get(i));
        int end = list.size();
        while (end > 2 && total > maxLen) {
            total -= list.get(end - 2).distanceTo(list.get(end - 1));
            end--;
        }
        if (end < list.size()) {
            this.points.clear();
            this.points.addAll(list.subList(0, end));
        }
    }

    /** Chaikin 切角：每段取 0.25 / 0.75 两点，做两遍 */
    private List<Vec3> smooth() {
        List<Vec3> cur = new ArrayList<>(this.points);
        for (int pass = 0; pass < SMOOTHING_PASSES; pass++) {
            if (cur.size() < 3) break;
            List<Vec3> next = new ArrayList<>(cur.size() * 2);
            next.add(cur.get(0));
            for (int i = 0; i + 1 < cur.size(); i++) {
                Vec3 a = cur.get(i);
                Vec3 b = cur.get(i + 1);
                next.add(a.lerp(b, 0.25));
                next.add(a.lerp(b, 0.75));
            }
            next.add(cur.get(cur.size() - 1));
            cur = next;
        }
        return cur;
    }

    /** 沿折线走 d 格后的位置 */
    private static Vec3 sampleDistance(List<Vec3> curve, double d) {
        if (curve.isEmpty()) return Vec3.ZERO;
        if (curve.size() == 1 || d <= 0.0) return curve.get(0);
        double walked = 0.0;
        for (int i = 1; i < curve.size(); i++) {
            Vec3 a = curve.get(i - 1);
            Vec3 b = curve.get(i);
            double seg = a.distanceTo(b);
            if (seg <= 1.0E-9) continue;
            if (walked + seg >= d) {
                return a.add(b.subtract(a).scale((d - walked) / seg));
            }
            walked += seg;
        }
        return curve.get(curve.size() - 1);
    }
}
