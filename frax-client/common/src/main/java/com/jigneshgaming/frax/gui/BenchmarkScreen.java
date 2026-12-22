package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.perf.Benchmark;
import java.util.ArrayList;
import java.util.List;

/** Starts benchmark runs and shows earlier results for comparison. */
public class BenchmarkScreen extends PanelScreen {
    public BenchmarkScreen(FraxClient frax, FraxScreen parent) {
        super(frax, parent, "FPS benchmark");
    }

    @Override
    protected int buildFooter(int y) {
        return footerRow(y, "Run 30 seconds", (Runnable) () -> frax.startBenchmark(30),
                "Run 60 seconds", (Runnable) () -> frax.startBenchmark(60));
    }

    @Override
    protected void buildBody(ScrollPanel body, int w) {
        List<String> lines = new ArrayList<>();
        lines.add("Turns your view in place while recording every frame.");
        lines.add("Stand in the same spot to compare settings fairly.");
        lines.add("");
        List<Benchmark.Result> history = Benchmark.history(frax.config);
        if (history.isEmpty()) {
            lines.add("No results yet.");
        } else {
            lines.add("Results (newest first):");
            history.forEach(r -> lines.add("  " + r.line()));
        }
        body.add(new DiagnosticsScreen.WrappedText(0, 0, w, lines, body));
    }
}
