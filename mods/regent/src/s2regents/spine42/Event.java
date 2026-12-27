package s2regents.spine42;

public class Event {
    private final EventData data;
    int intValue;
    float floatValue;
    String stringValue;
    float volume;
    float balance;
    final float time;

    public Event(float var1, EventData var2) {
        if (var2 == null) {
            throw new IllegalArgumentException("data cannot be null.");
        } else {
            this.time = var1;
            this.data = var2;
        }
    }

    public int getInt() {
        return this.intValue;
    }

    public void setInt(int var1) {
        this.intValue = var1;
    }

    public float getFloat() {
        return this.floatValue;
    }

    public void setFloat(float var1) {
        this.floatValue = var1;
    }

    public String getString() {
        return this.stringValue;
    }

    public void setString(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("stringValue cannot be null.");
        } else {
            this.stringValue = var1;
        }
    }

    public float getVolume() {
        return this.volume;
    }

    public void setVolume(float var1) {
        this.volume = var1;
    }

    public float getBalance() {
        return this.balance;
    }

    public void setBalance(float var1) {
        this.balance = var1;
    }

    public float getTime() {
        return this.time;
    }

    public EventData getData() {
        return this.data;
    }

    @Override
    public String toString() {
        return this.data.name;
    }
}
