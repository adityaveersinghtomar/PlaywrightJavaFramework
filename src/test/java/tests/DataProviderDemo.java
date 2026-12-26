package tests;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class DataProviderDemo {

  @DataProvider(name = "basicData") // Multi Dimensional arrays of objects.
  public Object[][] basicData()

  {

    return new Object[][] { { "user1@yahoo.com", "Password1" }, { "user2@yahoo.com", "Password2" } };

  }

  @Test(dataProvider = "basicData")
  public void testFillForm(String email, String password) {
    System.out.println(email);
    System.out.println(password);

  }

  // =====================================================================================

  // Data Provider with Hashmap
  @DataProvider(name = "hashMapData")
  public Object[][] hashMapData() {
    HashMap<String, String> user_1 = new HashMap<>();
    user_1.put("email", "user1@yahoo.com");
    user_1.put("password", "Password1");

    HashMap<String, String> user_2 = new HashMap<>();
    user_2.put("email", "user2@yahoo.com");
    user_2.put("password", "Password2");

    return new Object[][] { { user_1 }, { user_2 } };
  }

  @Test(dataProvider = "hashMapData")
  public void testWithHashMap(HashMap<String, String> data) {
    System.out.println(data.get("email"));
    System.out.println(data.get("password"));

  }

  // =========== reading data from Json and converting to HashMap object to handle
  // large data set==============

  // Line below piece of code can be fetched from net/AI, will not come in use in
  // future its a one time code piece.

  @DataProvider(name = "jsonData")
  public Object[][] jsonData() throws IOException {
    String jsonContent = new String(Files.readAllBytes(Paths.get("src/test/resources/testData_TC1.json")));

    Type type = new TypeToken<List<HashMap<String, String>>>() {
    }.getType();
    List<HashMap<String, String>> data = new Gson().fromJson(jsonContent, type);

    Object[][] result = new Object[data.size()][1];
    for (int i = 0; i < data.size(); i++) {
      result[i][0] = data.get(i);
    }
    return result;
  }

  @Test(groups = { "framework" }, dataProvider = "jsonData")
  public void testWithJson(HashMap<String, String> data) {
    System.out.println(data.get("email"));
    System.out.println(data.get("password"));
  }

}
