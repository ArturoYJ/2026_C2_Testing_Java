import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class SauceDemoTests {
    public static void main(String[] args) {
        // Arreglo con todos los usuarios requeridos
        String[] usuarios = {
                "standard_user", "locked_out_user", "problem_user",
                "performance_glitch_user", "error_user", "visual_user"
        };

        // Inicia driver: equivalente a webdriver.Firefox() o Chrome() en Python
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        for (String usuario : usuarios) {
            System.out.println("\n==========================================");
            System.out.println("Iniciando prueba con usuario: " + usuario);
            System.out.println("==========================================");

            try {
                driver.get("https://www.saucedemo.com/");

                // Login
                driver.findElement(By.id("user-name")).clear();
                driver.findElement(By.id("user-name")).sendKeys(usuario);
                driver.findElement(By.id("password")).clear();
                driver.findElement(By.id("password")).sendKeys("secret_sauce");
                driver.findElement(By.id("login-button")).click();

                // Manejo especial para el usuario bloqueado
                List<WebElement> errorElements = driver.findElements(By.cssSelector("h3[data-test='error']"));
                if (!errorElements.isEmpty()) {
                    System.out.println("LOG: El usuario " + usuario + " no pudo ingresar. Error: " + errorElements.get(0).getText());
                    continue; // Pasa al siguiente usuario
                }

                wait.until(ExpectedConditions.presenceOfElementLocated(By.id("inventory_container")));

                // Localizar elementos en la página
                List<WebElement> botonesAgregar = driver.findElements(By.xpath("//button[text()='Add to cart']"));
                List<WebElement> nombresItems = driver.findElements(By.className("inventory_item_name"));
                List<WebElement> preciosItems = driver.findElements(By.className("inventory_item_price"));

                // Agregar los primeros 4 artículos al carrito
                int itemsAAgregar = Math.min(4, botonesAgregar.size());
                for (int i = 0; i < itemsAAgregar; i++) {
                    String nombre = nombresItems.get(i).getText();
                    String precio = preciosItems.get(i).getText();
                    System.out.println("LOG: Agregando -> " + nombre + " | Precio: " + precio);
                    botonesAgregar.get(i).click();
                }

                // Validar carrito
                String cartBadge = wait.until(ExpectedConditions.presenceOfElementLocated(By.className("shopping_cart_badge"))).getText();
                System.out.println("LOG: Total de productos en el carrito para " + usuario + ": " + cartBadge);

                // Preparar la sesión para el siguiente usuario (Logout)
                driver.findElement(By.id("react-burger-menu-btn")).click();
                wait.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link"))).click();

            } catch (Exception e) {
                System.out.println("LOG: Excepción capturada durante la prueba de " + usuario + ": El diseño o comportamiento de este usuario presenta fallos.");
            }
        }

        // Termina sesión completamente
        driver.quit();
    }
}