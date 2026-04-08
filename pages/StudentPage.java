package pages;

import base.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class StudentPage extends BasePage {
    private By menuStudent = By.xpath("//div[contains(@class, 'v-list-item__title') and contains(text(), 'Quản lý học viên')]");
    private By btnAddNew = By.xpath("//button[contains(., 'Thêm mới')]");
    private By inputSearch = By.xpath("//input[contains(@placeholder, 'Search') or contains(@type, 'text')]");
    private By btnSaveForm = By.xpath("//div[contains(@class, 'v-card__actions')]//button[contains(., 'Thêm') or contains(., 'Lưu')]");
    private By btnSuccessOK = By.xpath("/html/body/div[2]/div/div[6]/button[1]");
    private By btnEditRow1 = By.xpath("//table/tbody/tr[1]//button[1]");
    private By btnDeleteRow1 = By.xpath("//table/tbody/tr[1]//button[2]");
    private By firstRow = By.xpath("//table/tbody/tr[1]");
    private By locInputDate = By.xpath("//label[contains(text(), 'Ngày sinh')]/..//input");
    
    private By btnConfirmDelete = By.xpath("//*[@id='app']/div[3]/div/div/div[3]/button[2]");
    
    private By locCellCode = By.xpath("//table/tbody/tr[1]/td[1]");
    private By locCellHoDem = By.xpath("//table/tbody/tr[1]/td[2]");
    private By locCellTen = By.xpath("//table/tbody/tr[1]/td[3]");
    private By locCellPhone = By.xpath("//table/tbody/tr[1]/td[4]");
    private By locCellEmail = By.xpath("//table/tbody/tr[1]/td[5]");

    public StudentPage(WebDriver driver) { super(driver); }

    public void goToMenu() {
        waitOverlayInvisibility();
        clickByJS(menuStudent);
    }

    public void clickAddNewButton() {
        waitOverlayInvisibility();
        clickByJS(btnAddNew);
    }

    public void fillStudentForm(String name, String code, String email, String phone, String addr, String dob, String gender) {
        fillInputByLabel("Họ và tên", name);
        fillInputByLabel("Mã số học viên", code);
        fillInputByLabel("Email", email);
        fillInputByLabel("Số điện thoại", phone);
        fillInputByLabel("Địa chỉ", addr);
        sendKeys(locInputDate, dob);
        driver.findElement(locInputDate).sendKeys(Keys.TAB);
        clickByJS(By.xpath("//label[contains(text(), '" + gender + "')]"));
    }

    public void clickSaveForm() {
        clickByJS(btnSaveForm);
    }

    public void addNewStudent(String name, String code, String email, String phone, String addr, String dob, String gender) {
        clickAddNewButton();
        fillStudentForm(name, code, email, phone, addr, dob, gender);
        clickSaveForm();
//        clickOK();
    }
    
    public void refreshPage() {
        driver.navigate().refresh();
        try { Thread.sleep(4000); } catch (Exception e) {} 
    }

    public void searchStudent(String keyword) {
        waitOverlayInvisibility();
        
        WebElement s = wait.until(ExpectedConditions.presenceOfElementLocated(inputSearch));
        scrollToElement(s);
        
        try {
            wait.until(ExpectedConditions.elementToBeClickable(s));
            s.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
            s.sendKeys(keyword, Keys.ENTER);
        } catch (Exception e) {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].value = '';", s);
            js.executeScript("arguments[0].value = arguments[1];", s, keyword);
            
            js.executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", s);
            js.executeScript("arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", s);
            js.executeScript("arguments[0].dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', keyCode: 13, bubbles: true }));", s);
        }
        
        try { Thread.sleep(2000); } catch (Exception e) {}
    }

    public boolean isNoDataFound() {
        try {
            List<WebElement> rows = driver.findElements(By.xpath("//table/tbody/tr"));
            if (rows.isEmpty() || rows.get(0).getText().contains("No data")) {
                return true;
            }
            return false;
        } catch (StaleElementReferenceException e) {
            try { Thread.sleep(500); } catch (Exception ex) {}
            List<WebElement> rows = driver.findElements(By.xpath("//table/tbody/tr"));
            return rows.isEmpty() || rows.get(0).getText().contains("No data");
        } catch (Exception e) { 
            return false; 
        }
    }

    public String getFirstRowText() { return getText(firstRow); }
    public String getStudentCodeText() { return getText(locCellCode); }
    public String getStudentFullNameText() { return getText(locCellHoDem) + " " + getText(locCellTen); }
    public String getStudentPhoneText() { return getText(locCellPhone); }
    public String getStudentEmailText() { return getText(locCellEmail); }

    // ĐÃ SỬA: Thay thế updateStudentName bằng hàm update toàn bộ thông tin
    public void updateStudentInfo(String name, String code, String email, String phone, String addr, String dob, String gender) {
        waitOverlayInvisibility();
        clickByJS(btnEditRow1);
        try { Thread.sleep(2000); } catch (Exception e) {}
        
        // Gọi lại hàm điền form có sẵn để fill đè data mới
        fillStudentForm(name, code, email, phone, addr, dob, gender);
        
        try {
            WebElement actionsDiv = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(@class, 'v-card__actions')]")));
            List<WebElement> buttons = actionsDiv.findElements(By.tagName("button"));
            clickByJS(buttons.get(buttons.size() - 1));
        } catch (Exception e) {
            clickByJS(By.xpath("//button[contains(., 'Lưu')]"));
        }
        clickOK();
    }

    public void deleteCurrentStudent() {
        waitOverlayInvisibility();
        WebElement btnDel = wait.until(ExpectedConditions.visibilityOfElementLocated(btnDeleteRow1));
        scrollToElement(btnDel);
        clickByJS(btnDel);
        
        try { Thread.sleep(1000); } catch (Exception e) {} 

        try {
            clickByJS(driver.findElement(btnConfirmDelete));
        } catch (Exception e) {
            List<WebElement> btns = driver.findElements(By.xpath("//button[contains(., 'Đồng ý') or contains(., 'Xóa') or contains(., 'Yes')]"));
            for (WebElement btn : btns) {
                if (btn.isDisplayed()) {
                    clickByJS(btn);
                    break;
                }
            }
        }
        
        clickOK();
        
        try { Thread.sleep(1000); } catch (Exception e) {}
    }

    public void clickOK() {
        waitOverlayInvisibility();
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            WebElement btnOK = shortWait.until(ExpectedConditions.elementToBeClickable(btnSuccessOK));
            clickByJS(btnOK);
            Thread.sleep(1000);
        } catch (Exception e) {}
    }
    
 // Bổ sung vào trang StudentPage.java
 // --- POPUP THÊM MỚI THÀNH CÔNG ---
    public String getSuccessToastTitle() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            // Tìm tiêu đề h2 bên trong popup có class swal2-icon-success
            WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class, 'swal2-icon-success')]//parent::div[contains(@class, 'swal2-popup')]//h2[@id='swal2-title']")
            ));
            return title.getText().trim();
        } catch (Exception e) {
            System.out.println("Lỗi: Không tìm thấy Tiêu đề Popup Thành Công.");
            return ""; 
        }
    }

    public String getSuccessToastMessage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            // Tìm nội dung bên trong popup có class swal2-icon-success
            WebElement message = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class, 'swal2-icon-success')]//parent::div[contains(@class, 'swal2-popup')]//div[@id='swal2-html-container']")
            ));
            return message.getText().trim();
        } catch (Exception e) {
            System.out.println("Lỗi: Không tìm thấy Nội dung Popup Thành Công.");
            return "";
        }
    }

    // --- POPUP THÔNG TIN NHẬP THIẾU ---
    public String getErrorToastTitle() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            // Tìm tiêu đề h2 bên trong popup có class swal2-icon-error
            WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class, 'swal2-icon-error')]//parent::div[contains(@class, 'swal2-popup')]//h2[@id='swal2-title']")
            ));
            return title.getText().trim();
        } catch (Exception e) {
            System.out.println("Lỗi: Không tìm thấy Tiêu đề Popup Nhập Thiếu.");
            return ""; 
        }
    }

    public String getErrorToastMessage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            // Tìm nội dung bên trong popup có class swal2-icon-error
            WebElement message = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class, 'swal2-icon-error')]//parent::div[contains(@class, 'swal2-popup')]//div[@id='swal2-html-container']")
            ));
            return message.getText().trim();
        } catch (Exception e) {
            System.out.println("Lỗi: Không tìm thấy Nội dung Popup Nhập Thiếu.");
            return "";
        }
    }
    
    public void closeSweetAlertPopup() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
            JavascriptExecutor js = (JavascriptExecutor) driver;
            WebElement okBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(@class, 'swal2-confirm')]")));
            js.executeScript("arguments[0].click();", okBtn);
            Thread.sleep(500); // Chờ popup biến mất hoàn toàn
        } catch (Exception e) {
            // Bỏ qua nếu không có popup nào cần đóng
        }
    }
    
    public void logout() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // 1. Đợi và click nút "Đăng xuất" ở menu bên trái (Thay xpath_nut_dang_xuat bằng XPath thật)
            WebElement logoutMenuBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@id=\"app\"]/div/nav/div[1]/div[2]/div[1]")));
            js.executeScript("arguments[0].click();", logoutMenuBtn);

            // 2. Đợi popup xuất hiện và click nút "OK"
            // XPath này tìm bất kỳ nút nào có chứa chữ "OK" trên màn hình
            WebElement okBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[.//span[contains(text(), 'OK')]] | //button[contains(text(), 'OK')]")));
            js.executeScript("arguments[0].click();", okBtn);

            System.out.println("   -> Click Đăng xuất thành công!");
            Thread.sleep(2000); // Đợi web chuyển hướng về trang Login
            
        } catch (Exception e) {
            System.out.println("Lỗi đăng xuất: " + e.getMessage());
        }
    }
    
//    public void logout() {
//        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
//        
//        // 1. Đợi và Click nút Đăng xuất
//        WebElement btnDangXuat = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@id=\"app\"]/div[1]/nav/div[1]/div[2]/div[1]")));
//        btnDangXuat.click();
//        
//        // 2. Đợi hộp thoại xác nhận hiện lên và Click nút OK
//        WebElement btnOk = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@id=\"app\"]/div[5]/div/div/div[3]/button[1]")));
//        btnOk.click();
//    }
}