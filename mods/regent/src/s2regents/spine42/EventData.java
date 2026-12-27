package s2regents.spine42;

public class EventData {
    final String name;
    int intValue;
    float floatValue;
    String stringValue;
    String audioPath;
    float volume;
    float balance;

    public EventData(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("name cannot be null.");
        } else {
            this.name = var1;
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

    public String getAudioPath() {
        return this.audioPath;
    }

    public void setAudioPath(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("audioPath cannot be null.");
        } else {
            this.audioPath = var1;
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

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
