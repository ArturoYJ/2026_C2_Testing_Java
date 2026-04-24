import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SauceDemoJUnitTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setup() {
        // Se ejecuta antes de CADA usuario
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get("https://www.saucedemo.com/");
    }

    @ParameterizedTest(name = "Probando con usuario: {0}")
    @ValueSource(strings = {
            "standard_user", "locked_out_user", "problem_user",
            "performance_glitch_user", "error_user", "visual_user"
    })
    public void testFlujoCompra(String usuario) {
        // 1. Login
        driver.findElement(By.id("user-name")).sendKeys(usuario);
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // 2. Manejo de usuario bloqueado
        List<WebElement> errorElements = driver.findElements(By.cssSelector("h3[data-test='error']"));
        if (!errorElements.isEmpty()) {
            String mensajeError = errorElements.get(0).getText();
            System.out.println("LOG: " + usuario + " bloqueado. " + mensajeError);

            // Si es 'locked_out_user', es un comportamiento esperado, pasamos el test
            if(usuario.equals("locked_out_user")) return;

            fail("Login fallido para usuario: " + usuario);
        }

        // 3. Validación de ingreso exitoso
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("inventory_container")));

        // 4. Agregar items
        List<WebElement> botonesAgregar = driver.findElements(By.xpath("//button[text()='Add to cart']"));
        List<WebElement> nombresItems = driver.findElements(By.className("inventory_item_name"));

        int itemsAAgregar = Math.min(4, botonesAgregar.size());
        assertTrue(itemsAAgregar > 0, "No hay productos para agregar");

        for (int i = 0; i < itemsAAgregar; i++) {
            System.out.println("LOG: Agregando -> " + nombresItems.get(i).getText());
            botonesAgregar.get(i).click();
        }

        // 5. Validación del Carrito (Aserción de JUnit)
        String cartBadge = wait.until(ExpectedConditions.presenceOfElementLocated(By.className("shopping_cart_badge"))).getText();
        assertEquals("4", cartBadge, "El número de items en el carrito no coincide para " + usuario);
    }

    @AfterEach
    public void tearDown() {
        // Se ejecuta después de cada test (independientemente de si falló o no)
        if (driver != null) {
            driver.quit();
        }
    }
}