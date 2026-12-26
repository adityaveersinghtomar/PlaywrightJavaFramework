package utils;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class DataProviderUtil {

  public static Object[][] getJsonDataToMap(String filePath) throws IOException {
    String jsonContent = new String(Files.readAllBytes(Paths.get(filePath)));

    Type type = new TypeToken<List<HashMap<String, String>>>() {
    }.getType();
    List<HashMap<String, String>> data = new Gson().fromJson(jsonContent, type);

    Object[][] result = new Object[data.size()][1];
    for (int i = 0; i < data.size(); i++) {
      result[i][0] = data.get(i);
    }
    return result;
  }

}
