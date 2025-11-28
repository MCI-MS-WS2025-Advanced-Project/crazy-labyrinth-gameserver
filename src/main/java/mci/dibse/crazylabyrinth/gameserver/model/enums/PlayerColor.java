package mci.dibse.crazylabyrinth.gameserver.model.enums;

import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;

public enum PlayerColor {
    RED {
        @Override
        public Coordinates getHomePosition(BoardSize boardSize) {
            return new Coordinates(0, 0); // top-left
        }
    },
    BLUE {
        @Override
        public Coordinates getHomePosition(BoardSize boardSize) {
            return new Coordinates(boardSize.getCols() - 1, 0); // top-right
        }
    },
    GREEN {
        @Override
        public Coordinates getHomePosition(BoardSize boardSize) {
            return new Coordinates(0, boardSize.getRows() - 1); // bottom-left
        }
    },
    YELLOW {
        @Override
        public Coordinates getHomePosition(BoardSize boardSize) {
            return new Coordinates(
                    boardSize.getCols() - 1, boardSize.getRows() - 1); // bottom-right
        }
    };

    /**
     * Get the home position for this player color on the given board.
     * Players start at the corners of the board.
     *
     * @param boardSize the board dimensions
     * @return the home position coordinates
     */
    public abstract Coordinates getHomePosition(BoardSize boardSize);
}
