package main;

import java.util.ArrayDeque;

/**
 * Breadth-first "distance to the player" map over the whole world. Every
 * monster reads it to find which neighbouring tile brings it closer, so a
 * whole horde can path-find for the cost of one search.
 */
public class PathFinder {
	GamePanel gp;
	public int[][] dist;
	int lastCol = -1, lastRow = -1;
	int refreshCounter = 0;

	public PathFinder(GamePanel gp) {
		this.gp = gp;
		dist = new int[gp.maxWorldCol][gp.maxWorldRow];
	}

	public void reset() {
		lastCol = -1;
		lastRow = -1;
	}

	public void update() {
		int col = gp.player.getCol();
		int row = gp.player.getRow();
		refreshCounter++;
		if (col != lastCol || row != lastRow || refreshCounter > 30) {
			compute(col, row);
			lastCol = col;
			lastRow = row;
			refreshCounter = 0;
		}
	}

	void compute(int startCol, int startRow) {
		for (int c = 0; c < gp.maxWorldCol; c++) {
			for (int r = 0; r < gp.maxWorldRow; r++) {
				dist[c][r] = -1;
			}
		}
		ArrayDeque<int[]> queue = new ArrayDeque<>();
		dist[startCol][startRow] = 0;
		queue.add(new int[] { startCol, startRow });
		int[][] dirs = { { 0, -1 }, { 0, 1 }, { -1, 0 }, { 1, 0 } };
		while (!queue.isEmpty()) {
			int[] cur = queue.poll();
			for (int[] d : dirs) {
				int nc = cur[0] + d[0];
				int nr = cur[1] + d[1];
				if (nc < 0 || nr < 0 || nc >= gp.maxWorldCol || nr >= gp.maxWorldRow) continue;
				if (dist[nc][nr] != -1 || !gp.cChecker.isWalkable(nc, nr)) continue;
				dist[nc][nr] = dist[cur[0]][cur[1]] + 1;
				queue.add(new int[] { nc, nr });
			}
		}
	}

	/** Steps from (col,row) to the player's tile; -1 if the player can't be reached from there. */
	public int distance(int col, int row) {
		if (col < 0 || row < 0 || col >= gp.maxWorldCol || row >= gp.maxWorldRow) return -1;
		return dist[col][row];
	}

	/** The neighbouring tile that is one step closer to the player, or null if there is none. */
	public int[] nextStep(int col, int row) {
		int here = distance(col, row);
		int[][] dirs = { { 0, -1 }, { 0, 1 }, { -1, 0 }, { 1, 0 } };
		int[] best = null;
		int bestDist = here == -1 ? Integer.MAX_VALUE : here;
		for (int[] d : dirs) {
			int nd = distance(col + d[0], row + d[1]);
			if (nd != -1 && nd < bestDist) {
				bestDist = nd;
				best = new int[] { col + d[0], row + d[1] };
			}
		}
		return best;
	}
}
