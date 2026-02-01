package ui;

import database.DBManager;
import game.GameEngine;
import game.ConsoleColors; 
import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;

public class MenuSystem {
    private Scanner scanner = new Scanner(System.in);
    private int currentUserId = -1;
    private String currentUsername = "";
    private String currentUserRole = "User";
    private Map<String, Runnable> mainMenuActions;

    public void start() {
        while (true) {
            clearScreen();
            printBanner();
            
            if (currentUserId == -1) {
                showAuthMenu();
            } else {
                initMenuActions(); 
                showMainMenu();
            }
        }
    }
    
    private void initMenuActions() {
        mainMenuActions = new HashMap<>();
        
        mainMenuActions.put("1", this::showSoloMenu); 
        mainMenuActions.put("2", () -> {
            clearScreen();
            DBManager.showLeaderboard(); 
        });
        mainMenuActions.put("3", this::showShopMenu);
        mainMenuActions.put("4", () -> {
            clearScreen();
            showConfig();
        });
        mainMenuActions.put("5", () -> {
            currentUserId = -1; 
            currentUsername = "";
            currentUserRole = "User";
            System.out.println(ConsoleColors.RED + "   Logged out..." + ConsoleColors.RESET);
            try { Thread.sleep(1000); } catch (Exception e) {}
        });

        if ("Admin".equalsIgnoreCase(currentUserRole)) {
            mainMenuActions.put("6", this::showAdminPanel);
        } else {
            mainMenuActions.put("7", this::processAdminPromotion);
        }
    }

    private void showMainMenu() {
        int coins = DBManager.getUserCoins(currentUserId);
        
        System.out.println(ConsoleColors.BRIGHT_WHITE + "   USER: " + ConsoleColors.CYAN + currentUsername + 
                           ConsoleColors.BRIGHT_WHITE + " | ROLE: " + currentUserRole + 
                           " | BALANCE: " + ConsoleColors.YELLOW + coins + " 💰" + ConsoleColors.RESET);
        System.out.println("   " + "=".repeat(40));
        System.out.println();

        printBigButton("1", "PLAY ZEN MODE", ConsoleColors.GREEN);
        printBigButton("2", "LEADERBOARD", ConsoleColors.YELLOW);
        printBigButton("3", "ITEM SHOP", ConsoleColors.PURPLE);
        printBigButton("4", "CONFIG", ConsoleColors.BLUE);
        printBigButton("5", "LOGOUT", ConsoleColors.RED);

        if ("Admin".equalsIgnoreCase(currentUserRole)) {
            printBigButton("6", "ADMIN PANEL", ConsoleColors.BRIGHT_RED);
        } else {
            printBigButton("7", "BECOME ADMIN", ConsoleColors.BRIGHT_BLACK); 
        }

        System.out.print(ConsoleColors.BRIGHT_WHITE + "\n   ► SELECT OPTION: " + ConsoleColors.RESET);
        String choice = scanner.nextLine();
        
        if (mainMenuActions.containsKey(choice)) {
            mainMenuActions.get(choice).run();
        } else {
            System.out.println(ConsoleColors.RED + "   Invalid option!" + ConsoleColors.RESET);
            try { Thread.sleep(500); } catch(Exception e){}
        }
    }

    private void processAdminPromotion() {
        System.out.print(ConsoleColors.BRIGHT_BLACK + "\n   🔒 ENTER ADMIN PASSWORD: " + ConsoleColors.RESET);
        String input = scanner.nextLine();

        if ("0550".equals(input)) {
            System.out.println(ConsoleColors.GREEN + "   ✅ PASSWORD ACCEPTED." + ConsoleColors.RESET);
            try { Thread.sleep(800); } catch(Exception e){}
            
            DBManager.promoteToAdmin(currentUserId);
            currentUserRole = "Admin";
            initMenuActions(); 
            
            System.out.println(ConsoleColors.CYAN + "   ⭐️ WELCOME, ADMINISTRATOR." + ConsoleColors.RESET);
            promptEnter();
        } else {
            System.out.println(ConsoleColors.RED + "   ⛔ ACCESS DENIED." + ConsoleColors.RESET);
            promptEnter();
        }
    }

    private void showAdminPanel() {
        while (true) {
            clearScreen();
            System.out.println(ConsoleColors.BRIGHT_RED + "--- ADMIN PANEL ---" + ConsoleColors.RESET);
            printBigButton("1", "BAN USER", ConsoleColors.RED);
            printBigButton("2", "UNBAN USER", ConsoleColors.GREEN);
            printBigButton("0", "BACK", ConsoleColors.BRIGHT_BLACK);

            System.out.print(ConsoleColors.BRIGHT_RED + "\n   ► ADMIN CHOICE: " + ConsoleColors.RESET);
            String choice = scanner.nextLine();

            if (choice.equals("0")) break;

            if (choice.equals("1")) {
                System.out.print("   Username to BAN: ");
                String user = scanner.nextLine();
                DBManager.banUser(user);
                promptEnter();
            } else if (choice.equals("2")) {
                System.out.print("   Username to UNBAN: ");
                String user = scanner.nextLine();
                DBManager.unbanUser(user);
                promptEnter();
            }
        }
    }

    private void showShopMenu() {
        while(true) {
            clearScreen();
            printBanner();
            int coins = DBManager.getUserCoins(currentUserId);
            
            System.out.println(ConsoleColors.PURPLE + "   ╔════════ BLOCK STYLES SHOP ════════╗");
            System.out.println("   ║ Balance: " + ConsoleColors.YELLOW + coins + " coins" + ConsoleColors.PURPLE + "                     ║");
            System.out.println("   ╚═══════════════════════════════════╝" + ConsoleColors.RESET);
            
            DBManager.showShop();
            
            System.out.println("\n   " + ConsoleColors.BRIGHT_BLACK + "[0] BACK TO MENU" + ConsoleColors.RESET);
            System.out.print(ConsoleColors.PURPLE + "   ► ENTER ITEM ID TO BUY: " + ConsoleColors.RESET);
            
            String itemInput = scanner.nextLine();
            int itemId = InputValidator.parseIntSafe(itemInput, 0, 100);
            
            if (itemId == 0) break;
            
            if (itemId > 0) {
                String result = DBManager.buyItem(currentUserId, itemId);
                System.out.println("\n   " + result);
                promptEnter();
            }
        }
    }

    private void showAuthMenu() {
        printBigButton("1", "LOGIN", ConsoleColors.CYAN);
        printBigButton("2", "REGISTER", ConsoleColors.GREEN);
        printBigButton("3", "EXIT GAME", ConsoleColors.BRIGHT_BLACK);

        System.out.print(ConsoleColors.BRIGHT_WHITE + "\n   ► CHOICE: " + ConsoleColors.RESET);
        String choice = scanner.nextLine();

        if (choice.equals("3")) {
            System.out.println(ConsoleColors.CYAN + "   Bye!" + ConsoleColors.RESET);
            System.exit(0);
        }

        if (choice.equals("1") || choice.equals("2")) {
            System.out.print("   Username: ");
            String user = scanner.nextLine();
            System.out.print("   Password: ");
            String pass = scanner.nextLine();

            if (!InputValidator.isValidUsername(user)) {
                System.out.println(ConsoleColors.RED + "   ❌ Invalid username! (3-20 chars)" + ConsoleColors.RESET);
                promptEnter();
                return;
            }

            if (choice.equals("1")) {
                int id = DBManager.loginUser(user, pass);
                if (id != -1) {
                    currentUserId = id;
                    currentUsername = user;
                    currentUserRole = DBManager.getUserRole(id);
                    if ("Banned".equalsIgnoreCase(currentUserRole)) {
                        System.out.println(ConsoleColors.RED + "   ⛔ YOU ARE BANNED." + ConsoleColors.RESET);
                        currentUserId = -1;
                        promptEnter();
                    }
                } else {
                    System.out.println(ConsoleColors.RED + "   ⛔ Login failed." + ConsoleColors.RESET);
                    promptEnter();
                }
            } else {
                if (DBManager.registerUser(user, pass)) {
                    System.out.println(ConsoleColors.GREEN + "   ✅ Registered! (+100 Bonus Coins)" + ConsoleColors.RESET);
                    promptEnter();
                } else {
                    System.out.println(ConsoleColors.RED + "   ⛔ Username taken." + ConsoleColors.RESET);
                    promptEnter();
                }
            }
        }
    }

    private void printBanner() {
        System.out.println(ConsoleColors.CYAN);
        System.out.println("   ████████╗███████╗████████╗██████╗ ██╗███████╗");
        System.out.println("   ╚══██╔══╝██╔════╝╚══██╔══╝██╔══██╗██║██╔════╝");
        System.out.println("      ██║   █████╗     ██║   ██████╔╝██║███████╗");
        System.out.println("      ██║   ██╔══╝     ██║   ██╔══██╗██║╚════██║");
        System.out.println("      ██║   ███████╗   ██║   ██║  ██║██║███████║");
        System.out.println("      ╚═╝   ╚══════╝   ╚═╝   ╚═╝  ╚═╝╚═╝╚══════╝");
        System.out.println(ConsoleColors.RESET);
    }

    private void printBigButton(String key, String text, String color) {
        System.out.println(color + "   ╔══════════════════════════════════╗");
        System.out.println("   ║  [" + key + "] " + String.format("%-26s", text) + "║");
        System.out.println("   ╚══════════════════════════════════╝" + ConsoleColors.RESET);
    }
    
    private void promptEnter() {
        System.out.println(ConsoleColors.BRIGHT_BLACK + "   Press Enter..." + ConsoleColors.RESET);
        scanner.nextLine();
    }
    
    private void showSoloMenu() {
        System.out.println(ConsoleColors.CYAN + "\n   Starting ZEN MODE..." + ConsoleColors.RESET);
        try { Thread.sleep(800); } catch (Exception e) {}
        
        GameEngine game = new GameEngine("Zen", currentUserId);
        game.start();
    }
    
    private void showConfig() {
         clearScreen();
         printBanner();
         System.out.println(ConsoleColors.BLUE + "   ╔════════ CONFIGURATION ════════╗" + ConsoleColors.RESET);
         System.out.println("   ║  A / D   : Move Left/Right    ║");
         System.out.println("   ║  W       : Rotate             ║");
         System.out.println("   ║  S       : Soft Drop          ║");
         System.out.println("   ║  SPACE   : Hard Drop          ║");
         System.out.println("   ╚═══════════════════════════════╝");
         promptEnter();
    }
    
    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}