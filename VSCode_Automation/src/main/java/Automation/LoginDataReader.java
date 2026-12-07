
package Automation;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.FileReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public class LoginDataReader {

    // Account details
    public static class Account {

        public int slNo;
        public String username;
        public String password;
    }

    // Read accounts from JSON
    public static List<Account> readAccounts(String filePath)
            throws Exception {

        List<Account> accounts = new ArrayList<>();

        try (Reader reader = new FileReader(filePath)) {

            JsonArray jsonArray = JsonParser.parseReader(reader)
                                            .getAsJsonArray();

            for (int i = 0; i < jsonArray.size(); i++) {

                JsonObject jsonObject =
                        jsonArray.get(i).getAsJsonObject();

                Account account = new Account();

                account.slNo = jsonObject.get("SlNo.").getAsInt();
                account.username = jsonObject.get("Username").getAsString();
                account.password = jsonObject.get("Password").getAsString();

                accounts.add(account);
            }
        }

        return accounts;
    }
}
