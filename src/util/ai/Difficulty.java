package util.ai;

public enum Difficulty {
    
    EASY("初级", 1, 50),
    MEDIUM("中级", 2, 100),
    HARD("高级", 3, 200),
    PROFESSIONAL("专业", 4, 400);
    
    private final String name;
    private final int level;
    private final int thinkingTime;
    
    Difficulty(String name, int level, int thinkingTime) {
        this.name = name;
        this.level = level;
        this.thinkingTime = thinkingTime;
    }
    
    public String getName() {
        return name;
    }
    
    public int getLevel() {
        return level;
    }
    
    public int getThinkingTime() {
        return thinkingTime;
    }
    
    @Override
    public String toString() {
        return name;
    }
}
