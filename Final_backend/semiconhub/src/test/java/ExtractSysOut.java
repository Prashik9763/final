import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExtractSysOut {
    public static void main(String[] args) throws Exception {
        String content = new String(Files.readAllBytes(Paths.get("d:/Asta_Project/Final_backend/semiconhub/target/surefire-reports/TEST-com.semiconductor.backend.AuthServiceTest2.xml")));
        Matcher m = Pattern.compile("<system-out><!\\[CDATA\\[(.*?)]]></system-out>", Pattern.DOTALL).matcher(content);
        if (m.find()) {
            Files.write(Paths.get("d:/Asta_Project/Final_backend/semiconhub/src/test/java/sysout.txt"), m.group(1).getBytes());
        }
    }
}
