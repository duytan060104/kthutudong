package pages;

import base.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.util.List;

public class AssignmentPage extends BasePage {

    private By btnAddNew = By.xpath("//header//a[contains(@href, 'them-moi')]");
    private By txtAssignmentName = By.xpath("//input[@name='title' and @type='text']");
    private By btnAddQuestionBlock = By.xpath("//button[contains(., 'Thêm câu hỏi')]");
    
    private By btnSubmit = By.xpath("/html/body/div/div/div/main/div/div/div/form/div/div[2]/button");
    
    private By btnConfirmSwal = By.xpath("//button[contains(@class, 'swal2-confirm')]");
    private By menuAssignment = By.xpath("//a[contains(@href, '/quan-tri-vien/bai-tap')]");

    public AssignmentPage(WebDriver driver) {
        super(driver);
    }

    private void pasteText(By locator, String text, String stepDescription) {
        try {
            WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            scrollToElement(input);
            clickByJS(input); 
            
            // Tối ưu tốc độ: Xóa sleep, gộp phím để chạy tức thì
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE); 
            
            // Dán dữ liệu
            StringSelection selection = new StringSelection(text);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
            input.sendKeys(Keys.chord(Keys.CONTROL, "v"));
            
            // THỦ THUẬT ÉP VUE.JS: Gõ thêm 1 dấu cách, xóa, ấn TAB liên tục không chờ
            input.sendKeys(" ", Keys.BACK_SPACE, Keys.TAB);

        } catch (Exception e) {
            System.err.println("[LỖI] Không thể paste text tại bước: " + stepDescription);
        }
    }

    public void goToMenu() {
        try {
            waitOverlayInvisibility();
            clickByJS(wait.until(ExpectedConditions.elementToBeClickable(menuAssignment)));
            Thread.sleep(500);
        } catch (Exception e) {}
    }

    public void clickAddNewButton() {
        try {
            waitOverlayInvisibility();
            clickByJS(wait.until(ExpectedConditions.elementToBeClickable(btnAddNew)));
            Thread.sleep(1000); // Giảm nhẹ chờ load trang
        } catch (Exception e) {}
    }

    public void fillAssignmentName(String name) {
        pasteText(txtAssignmentName, name, "Nhập tên bài tập");
    }

    public void uploadAvatar(String filePath) {
        try {
            By avatarArea = By.xpath("//label[text()='Nội dung câu hỏi']/parent::div//input[@type='file']/parent::div");
            WebElement uploadZone = wait.until(ExpectedConditions.elementToBeClickable(avatarArea));
            clickByJS(uploadZone);
            Thread.sleep(1000); // Giảm từ 2000ms xuống 1000ms mở hộp thoại

            StringSelection select = new StringSelection(filePath);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(select, null);
            Robot robot = new Robot();
            robot.keyPress(KeyEvent.VK_CONTROL);
            robot.keyPress(KeyEvent.VK_V);
            robot.keyRelease(KeyEvent.VK_V);
            robot.keyRelease(KeyEvent.VK_CONTROL);
            Thread.sleep(300); // Giảm từ 500ms xuống 300ms
            robot.keyPress(KeyEvent.VK_ENTER);
            robot.keyRelease(KeyEvent.VK_ENTER);
            Thread.sleep(500); // Giảm từ 1000ms xuống 500ms
        } catch (Exception e) {}
    }

    public void clickAddQuestionBlock() {
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnAddQuestionBlock));
            scrollToElement(btn);
            clickByJS(btn);
            Thread.sleep(200); // Giảm mạnh từ 1000ms xuống 200ms để click nhanh hơn
        } catch (Exception e) {}
    }

    public void fillQuestionAndAnswers(int questionIndex, String questionContent, List<String> answers, int correctIndex) {
        try {
            By expandBtn = By.xpath("(//button[.//h3[contains(text(), 'Câu hỏi số')]])[" + questionIndex + "]");
            try {
                WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(expandBtn));
                if (!btn.getAttribute("class").contains("active")) {
                    clickByJS(btn);
                    Thread.sleep(200); // Giảm từ 500ms
                }
            } catch (Exception ex) {}

            By qContentInput = By.xpath("(//label[text()='Nội dung câu hỏi']/following-sibling::input)[" + questionIndex + "]");
            pasteText(qContentInput, questionContent, "Nội dung Câu " + questionIndex);

            for (int i = 0; i < answers.size(); i++) {
                int globalAnswerIndex = (questionIndex - 1) * 4 + (i + 1);
                By aContentInput = By.xpath("(//label[text()='Câu trả lời']/following-sibling::input)[" + globalAnswerIndex + "]");
                pasteText(aContentInput, answers.get(i), "Đáp án " + (i+1) + " Câu " + questionIndex);

                if (i == correctIndex) {
                    try {
                        String scopeXPath = "(//button[.//h3[contains(text(), 'Câu hỏi số')]])[" + questionIndex + "]/following-sibling::div";
                        By correctCheckbox = By.xpath("(" + scopeXPath + "//input[@type='checkbox'])[" + (i + 1) + "]");
                        WebElement chk = wait.until(ExpectedConditions.presenceOfElementLocated(correctCheckbox));
                        clickByJS(chk);
                    } catch (Exception e) {
                        System.err.println("[LỖI] Không thể tick chọn đáp án đúng ở Câu " + questionIndex);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[LỖI TỔNG] Lỗi nhập Câu " + questionIndex);
        }
    }

    public void clickSubmitAssignment() {
        try {
            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
            Thread.sleep(200);
            
            WebElement submitBtn = wait.until(ExpectedConditions.presenceOfElementLocated(btnSubmit));
            clickByJS(submitBtn);
            System.out.println("-> Đã click nút LƯU/THÊM bài tập thành công.");
            wait.until(ExpectedConditions.visibilityOfElementLocated(btnConfirmSwal));
        } catch (Exception e) {
            System.err.println("[LỖI] Không thể click nút THÊM LƯU BÀI TẬP: " + e.getMessage());
        }
    }

    public void clickConfirmSwal() {
        try {
            clickByJS(wait.until(ExpectedConditions.elementToBeClickable(btnConfirmSwal)));
            Thread.sleep(500);
        } catch (Exception e) {}
    }

    public void clickEditByAssignmentName(String assignmentName) {
        try {
            By btnEdit = By.xpath("//tr[contains(., '" + assignmentName + "')]//a[contains(@href, 'chinh-sua')]");
            WebElement editIcon = wait.until(ExpectedConditions.presenceOfElementLocated(btnEdit));
            scrollToElement(editIcon);
            clickByJS(editIcon);
            Thread.sleep(500);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi click Edit bài tập: " + assignmentName, e); 
        }
    }

    public String getQuestionContent(int questionIndex) {
        try {
            By expandBtn = By.xpath("(//button[.//h3[contains(text(), 'Câu hỏi số')]])[" + questionIndex + "]");
            try { 
                WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(expandBtn));
                scrollToElement(btn);
                Thread.sleep(200); 
                clickByJS(btn); 
                Thread.sleep(300); 
            } catch (Exception e) {}

            By qContentInput = By.xpath("(//label[text()='Nội dung câu hỏi']/following-sibling::input)[" + questionIndex + "]");
            WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(qContentInput));
            
            scrollToElement(input);
            Thread.sleep(100);

            return input.getAttribute("value");
        } catch (Exception e) { 
            return null; 
        }
    }
}