package x.Entt.ElevatorsX.Utils;

public enum FileType {
    CONFIG("config"),
    MESSAGES("messages");

    private final String fileName;

    FileType(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }
}