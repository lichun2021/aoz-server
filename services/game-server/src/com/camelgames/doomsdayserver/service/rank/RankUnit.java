package com.camelgames.doomsdayserver.service.rank;

public class RankUnit {

    public static final int NOT_RANKING = -1;

    private long id;

    private long score;

    private long score2;

    private long score3;

    private int index;

    public long getId() {
        return id;
    }

    public RankUnit setId(long id) {
        this.id = id;
        return this;
    }

    public long getScore() {
        return score;
    }

    public RankUnit setScore(long score) {
        this.score = score;
        return this;
    }

    public int getIndex() {
        return index;
    }

    public RankUnit setIndex(int index) {
        this.index = index;
        return this;
    }

    public long getScore2() {
        return score2;
    }

    public RankUnit setScore2(long score2) {
        this.score2 = score2;
        return this;
    }

    public long getScore3() {
        return score3;
    }

    public RankUnit setScore3(long score3) {
        this.score3 = score3;
        return this;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + (int) (id ^ (id >>> 32));
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        RankUnit other = (RankUnit) obj;
        if (id != other.id)
            return false;
        return true;
    }

    public RankUnit copyNew() {
        return new RankUnit().setId(this.id).setScore(this.score).setScore2(this.score2).setScore3(this.score3).setIndex(this.index);
    }

}
