
package Automation;

import java.util.List;

public class TestJsonReader {

    public static void main(String[] args) throws Exception {

        List<LoginDataReader.Account> accounts =
                LoginDataReader.readAccounts(
                    "VSCode_Automation/TestData/loginData.json"
                );

        System.out.println("Total accounts: " + accounts.size());

        for (LoginDataReader.Account account : accounts) {

            System.out.println("Sl No: " + account.slNo);
            System.out.println("Username: " + account.username);
            System.out.println("----------------------");
        }
    }
}
