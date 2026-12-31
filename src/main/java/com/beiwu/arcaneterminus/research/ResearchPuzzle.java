package com.beiwu.arcaneterminus.research;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.research.note.HexGrid;
import com.leclowndu93150.thaumaturge.content.research.note.HexGrid.Hex;
import com.leclowndu93150.thaumaturge.content.research.note.NoteRules;
import com.leclowndu93150.thaumaturge.content.research.note.ResearchNoteData;
import com.leclowndu93150.thaumaturge.content.research.note.ResearchNoteData.Cell;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class ResearchPuzzle {
    private static final Hex CENTER = new Hex(0, 0);
    private static final Set<String> CHALLENGES = Set.of("limit_matrix", "infinity_wand_cap",
            "arcane_singularity_focus", "infinitus_collector_endless", "paradox_black_hole");
    private final Map<Holder<IAspect>, List<Holder<IAspect>>> links = new LinkedHashMap<>();
    private final Map<Holder<IAspect>, Map<Holder<IAspect>, List<Holder<IAspect>>>> paths = new HashMap<>();
    private final List<Cell> roots;
    private final int radius;
    private final List<Hex> disk;
    private final int holes;
    private final Map<Hex, Holder<IAspect>> network = new LinkedHashMap<>();
    private final Set<Hex> occupied = new HashSet<>();

    public ResearchPuzzle(ResearchNoteData note) {
        roots = note.cells().stream().filter(c -> c.type() == ResearchNoteData.TYPE_ROOT).toList();
        radius = roots.stream().mapToInt(c -> HexGrid.distance(CENTER, c.hex())).max().orElse(0);
        disk = HexGrid.disk(radius);
        int originalHoles = disk.size() - note.cells().size();
        holes = CHALLENGES.contains(note.entry().getPath()) && radius == 4 ? 24 : Math.max(4, originalHoles * 2);
        for (Cell root : roots) collect(root.aspectOrNull());
    }

    private void collect(Holder<IAspect> aspect) {
        if (links.putIfAbsent(aspect, new ArrayList<>()) != null) return;
        for (var part : aspect.value().components()) {
            collect(part);
            links.get(aspect).add(part);
            links.get(part).add(aspect);
        }
    }

    public ResearchNoteData generate(ResearchNoteData original, RandomSource random) {
        if (roots.size() < 2 || holes <= 0) return original;
        for (int first = 0; first < roots.size(); first++) {
            var solution = connect(first);
            if (solution == null) continue;
            if (original.cells().size() == disk.size() - holes && verify(original, solution)) return original;
            var blanks = new ArrayList<>(disk);
            blanks.removeAll(occupied);
            var remaining = new LinkedHashSet<>(disk);
            var missing = new ArrayList<>(blanks);
            missing.removeAll(original.cellMap().keySet());
            int removed = 0;
            while (!blanks.isEmpty() && removed < holes) {
                Hex hex = missing.isEmpty() ? blanks.get(random.nextInt(blanks.size())) : missing.removeLast();
                blanks.remove(hex);
                remaining.remove(hex);
                if (roots.stream().anyMatch(root -> neighbours(root.hex(), remaining) < 2)) remaining.add(hex);
                else removed++;
            }

            if (removed < holes) continue;
            var cells = new LinkedHashMap<Hex, Cell>();
            for (Hex hex : remaining) cells.put(hex, new Cell(hex, ResearchNoteData.TYPE_BLANK, Optional.empty()));
            for (Cell root : roots) cells.put(root.hex(), root);
            var puzzle = original.withCells(List.copyOf(cells.values()));
            if (verify(puzzle, solution)) return puzzle;
        }
        // An external data pack may supply roots disconnected in the component graph.
        return original;
    }

    private static int neighbours(Hex hex, Set<Hex> board) {
        int count = 0;
        for (int d = 0; d < 6; d++) if (board.contains(hex.neighbour(d))) count++;
        return count;
    }

    public static boolean verify(ResearchNoteData board, Map<Hex, Holder<IAspect>> solution) {
        var cells = board.cellMap();
        for (var step : solution.entrySet()) {
            var cell = cells.get(step.getKey());
            if (cell == null) return false;
            if (cell.type() == ResearchNoteData.TYPE_BLANK)
                board = board.withCell(step.getKey(), ResearchNoteData.TYPE_PLACED, step.getValue());
        }
        return NoteRules.checkCompletion(board, a -> true).complete();
    }

    public Map<Hex, Holder<IAspect>> connect(int first) {
        occupied.clear();
        network.clear();
        for (Cell root : roots) occupied.add(root.hex());
        Cell start = roots.get(first);
        network.put(start.hex(), start.aspectOrNull());
        var pending = new ArrayList<>(roots);
        pending.remove(start);
        while (!pending.isEmpty()) {
            Route best = null;
            for (Cell target : pending) {
                var chain = paths.computeIfAbsent(target.aspectOrNull(), this::pathsTo);
                for (var from : network.entrySet()) {
                    int distance = HexGrid.distance(from.getKey(), target.hex());
                    if (best != null && distance >= best.path.size()) continue;
                    var aspects = chain.get(from.getValue());
                    if (aspects == null) continue;
                    int length = aspects.size() - 1;
                    if (length == 0) continue;
                    // Two extra steps can always be filled by following an edge out and back.
                    while (length < distance) length += 2;
                    if (best != null && length >= best.path.size()) continue;
                    var path = new ArrayList<Hex>();
                    if (trace(from.getKey(), target.hex(), length, path, new int[]{512}))
                        best = new Route(target, path, aspects);
                }
            }
            if (best == null) return null;
            pending.remove(best.target);
            int extra = best.path.size() - best.aspects.size() + 1;
            for (int i = 1; i <= best.path.size(); i++) {
                Hex hex = best.path.get(i - 1);
                network.put(hex, best.aspects.get(i <= extra ? i % 2 : i - extra));
                occupied.add(hex);
            }
        }
        return Map.copyOf(network);
    }

    private record Route(Cell target, List<Hex> path, List<Holder<IAspect>> aspects) {}

    private Map<Holder<IAspect>, List<Holder<IAspect>>> pathsTo(Holder<IAspect> target) {
        Map<Holder<IAspect>, List<Holder<IAspect>>> paths = new HashMap<>();
        paths.put(target, List.of(target));
        var queue = new ArrayDeque<Holder<IAspect>>();
        queue.add(target);
        while (!queue.isEmpty()) {
            var current = queue.remove();
            for (var next : links.get(current)) {
                if (paths.containsKey(next)) continue;
                var chain = new ArrayList<>(paths.get(current));
                chain.addFirst(next);
                paths.put(next, chain);
                queue.add(next);
            }
        }
        return paths;
    }

    private boolean trace(Hex from, Hex target, int remaining, List<Hex> path, int[] budget) {
        if (from.equals(target)) return remaining == 0;
        if (--budget[0] < 0 || HexGrid.distance(from, target) > remaining) return false;
        for (int d = 0; d < 6; d++) {
            Hex next = from.neighbour(d);
            if (HexGrid.distance(CENTER, next) > radius || path.contains(next)
                    || occupied.contains(next) && !next.equals(target)) continue;
            path.add(next);
            if (trace(next, target, remaining - 1, path, budget)) return true;
            path.removeLast();
        }
        return false;
    }
}
