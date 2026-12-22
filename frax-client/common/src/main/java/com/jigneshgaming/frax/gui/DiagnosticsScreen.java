package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.perf.AutoConfig;
import com.jigneshgaming.frax.perf.Benchmark;
import com.jigneshgaming.frax.perf.FrameStats;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.platform.Option;
import com.jigneshgaming.frax.platform.Platform;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Performance Diagnostics, the FPS Benchmark, Graphics Auto Config and the
 * Render Distance Advisor in one report.
 */
public class DiagnosticsScreen extends PanelScreen {
    public static final String[][] PERFORMANCE_MODS = {
            {"sodium", "Sodium"}, {"lithium", "Lithium"}, {"ferritecore", "FerriteCore"},
            {"immediatelyfast", "ImmediatelyFast"}, {"modernfix", "ModernFix"}, {"entityculling", "Entity Culling"},
            {"moreculling", "More Culling"}, {"dynamic_fps", "Dynamic FPS"},
    };

    private AutoConfig.Recommendation recommendation;
    private AutoConfig.Recommendation distance;

    public DiagnosticsScreen(FraxClient frax, FraxScreen parent) {
        super(frax, parent, "Performance diagnostics");
    }

    @Override
    protected int preferredWidth() {
        return 400;
    }

    @Override
    protected int preferredHeight() {
        return 270;
    }

    @Override
    protected int buildFooter(int y) {
        return footerRow(y, "Benchmark 30s", (Runnable) () -> frax.startBenchmark(30),
                "Copy report", (Runnable) () -> {
                    frax.game.setClipboard(String.join("\n", report()));
                    toast("Report copied");
                });
    }

    private void compute() {
        recommendation = AutoConfig.recommend(frax.device());
        int current = (int) Math.round(frax.game.options().get(Option.RENDER_DISTANCE));
        distance = AutoConfig.adviseRenderDistance(frax.device(), frax.frames.window(60), current, 60);
    }

    private List<String> report() {
        compute();
        List<String> out = new ArrayList<>();
        out.add("FRAX CLIENT diagnostics");
        out.add("Device: " + frax.device().summary());
        out.add("Minecraft " + frax.platform.minecraftVersion() + " | Fabric Loader " + frax.platform.loaderVersion()
                + " | Java " + Runtime.version().feature());
        FrameStats.Summary s = frax.frames.window(60);
        out.add(s.samples() == 0 ? "No frame data yet." : String.format(Locale.ROOT,
                "Last %d frames: avg %.0f FPS, 1%% low %.0f, 0.1%% low %.0f, worst %.0f ms, %d stutters",
                s.samples(), s.averageFps(), s.onePercentLow(), s.pointOnePercentLow(), s.worstFrameMs(),
                s.stutters()));
        Runtime rt = Runtime.getRuntime();
        out.add("Java memory: " + (rt.totalMemory() - rt.freeMemory()) / 1048576 + " of "
                + rt.maxMemory() / 1048576 + " MB used");
        out.add("Performance mods:");
        for (String[] mod : PERFORMANCE_MODS) {
            String version = frax.platform.mods().stream().filter(m -> m.id().equals(mod[0]))
                    .map(Platform.LoadedMod::version).findFirst().orElse(null);
            out.add("  " + mod[1] + ": " + (version == null ? "not installed" : version));
        }
        out.add("Advised profile: " + recommendation.profileId());
        recommendation.reasons().forEach(r -> out.add("  - " + r));
        out.add("Advised render distance: " + distance.renderDistance() + " chunks");
        distance.reasons().forEach(r -> out.add("  - " + r));
        List<String> problems = frax.problems();
        out.add(problems.isEmpty() ? "No problems detected." : "Warnings:");
        problems.forEach(p -> out.add("  ! " + p));
        List<Benchmark.Result> history = Benchmark.history(frax.config);
        if (!history.isEmpty()) {
            out.add("Benchmarks:");
            history.stream().limit(5).forEach(r -> out.add("  " + r.line()));
        }
        return out;
    }

    @Override
    protected void buildBody(ScrollPanel body, int w) {
        List<String> lines = report();
        int y = 0;
        body.add(new Widgets.Button(0, y, w / 2 - 2, 15, "Apply profile: " + recommendation.profileId(), () -> {
            frax.applyRecommendedProfile();
            toast("Profile applied");
            requestRebuild();
        }));
        body.add(new Widgets.Button(w / 2 + 2, y, w / 2 - 2, 15,
                "Set render distance " + distance.renderDistance(), () -> {
            frax.game.options().set(Option.RENDER_DISTANCE, distance.renderDistance());
            frax.game.options().save();
            toast("Render distance set to " + distance.renderDistance());
            requestRebuild();
        }));
        y += 19;
        body.add(new WrappedText(0, y, w, lines, body));
    }

    /** A block of wrapped lines that sizes itself on first render. */
    static class WrappedText extends Widget {
        private final List<String> lines;
        private final ScrollPanel owner;
        private List<String> wrapped;

        WrappedText(int x, int y, int w, List<String> lines, ScrollPanel owner) {
            super(x, y, w, Math.max(10, lines.size() * 10));
            this.lines = lines;
            this.owner = owner;
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            if (wrapped == null) {
                wrapped = new ArrayList<>();
                for (String line : lines) {
                    wrapped.addAll(Draw.wrap(c, line, w - 4));
                }
                h = wrapped.size() * 10;
                owner.reserve(y + h + 4);
            }
            for (int i = 0; i < wrapped.size(); i++) {
                String s = wrapped.get(i);
                int color = s.startsWith("  !") ? t.warning() : s.startsWith("  ") ? t.muted() : t.text();
                c.text(s, x, y + i * 10, color, false);
            }
        }
    }
}
