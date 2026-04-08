package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LearningPage {
    WebDriver driver;

    public LearningPage(WebDriver driver) {
        this.driver = driver;
    }

    public void selectCourse() {
        driver.findElement(By.linkText("Lập trình Web cơ bản")).click();
    }
    
    public void selectCourse2() {
        driver.findElement(By.linkText("Kỹ thuật phần mềm")).click();
    }

    // Các hàm tương tác cho TC1, TC2, TC3, TC4
    public void clickChapter(int i) {
        driver.findElement(By.xpath("//*[@id=\"v-main-app\"]/div/div/div[3]/div/div[1]/div/div[1]/div[" + i + "]")).click();
    }

    public void clickLesson(int chapterIdx, int lessonIdx) {
        String xpath = "//*[@id=\"v-main-app\"]/div/div/div[3]/div/div[1]/div/div[1]/div[" + chapterIdx + "]/div/div/div/div[" + lessonIdx + "]";
        driver.findElement(By.xpath(xpath)).click();
    }

    public String getChapterTitle(int i) {
        return driver.findElement(By.xpath("//*[@id=\"v-main-app\"]/div/div/div[3]/div/div/div/div[1]/div[" + i + "]/button/div[1]")).getText();
    }

    public String getChapterDescription(int i) {
        return driver.findElement(By.xpath("//*[@id=\"v-main-app\"]/div/div/div[3]/div/div/div/div[1]/div[" + i + "]/div/div/p")).getText();
    }

    public String getLessonTitle(int chapterIdx, int lessonIdx) {
        return driver.findElement(By.xpath("//*[@id=\"v-main-app\"]/div/div/div[3]/div/div/div/div[1]/div[" + chapterIdx + "]/div/div/div/div[" + lessonIdx + "]/button/div[1]")).getText();
    }
    
    public String getLessonDescription(int chapterIdx, int lessonIdx) {
        return driver.findElement(By.xpath("//*[@id=\"v-main-app\"]/div/div/div[3]/div/div/div/div[1]/div[" + chapterIdx + "]/div/div/div/div[" + lessonIdx + "]/div/div/p")).getText();
    }

    // Navigation cho TC5
    public void clickNavMenu() {
        driver.findElement(By.xpath("//*[@id=\"app\"]/div/nav/div[1]/div[2]/a")).click();
    }

    public void clickSubMenu() {
        driver.findElement(By.xpath("//*[@id=\"app\"]/div/nav/div[1]/div[2]/div[1]/div[2]/a[1]/div")).click();
    }
    
    public void closeVideoIcon(int chapter, int lesson) {
        driver.findElement(By.xpath("//*[@id=\"v-main-app\"]/div/div/div[3]/div/div/div/div[1]/div["+chapter+"]/div/div/div/div["+lesson+"]/div/div/div/div/div/div[3]/button/span/i")).click();
    }
    
    public void closeVideoIcon2() {
    	driver.findElement(By.xpath("/html/body/div/div/div[3]/div/div/div[3]/button")).click();
    }
    
    //Bắt đầu từ đây
    
    public void diendan() {
    	driver.findElement(By.xpath("/html/body/div/div/div/main/div/div/div[2]/div/div[2]/div/div[3]")).click();
    }
    
    public void comment() {
    	driver.findElement(By.xpath("/html/body/div/div/div/main/div/div/div[3]/div/div[2]/div/div/div[1]/div[2]/div[2]/form/div/div/div/div/div/input")).click();
    }
    
    public void comment2() {
    	driver.findElement(By.xpath("/html/body/div/div/div/main/div/div/div[3]/div/div[2]/div/div/div[2]/div[2]/div[2]/form/div/div/div/div/div/input")).click();
    }
    
    public void comment3() {
    	driver.findElement(By.xpath("/html/body/div/div/div/main/div/div/div[3]/div/div[2]/div/div/div[3]/div[2]/div[2]/form/div/div/div/div/div/input")).click();
    }
    
    public void inputComment1(String content) {
        WebElement input = driver.findElement(By.xpath("/html/body/div/div/div/main/div/div/div[3]/div/div[2]/div/div/div[1]/div[2]/div[2]/form/div/div/div/div/div/input"));
        input.clear();
        input.sendKeys(content);
        input.sendKeys(Keys.ENTER);
    }
    
    public void inputComment2(String content) {
        WebElement input = driver.findElement(By.xpath("/html/body/div/div/div/main/div/div/div[3]/div/div[2]/div/div/div[2]/div[2]/div[2]/form/div/div/div/div/div/input"));
        input.clear();
        input.sendKeys(content);
        input.sendKeys(Keys.ENTER);
    }
    
    public void inputComment3(String content) {
        WebElement input = driver.findElement(By.xpath("/html/body/div/div/div/main/div/div/div[3]/div/div[2]/div/div/div[3]/div[2]/div[2]/form/div/div/div/div/div/input"));
        input.clear();
        input.sendKeys(content);
        input.sendKeys(Keys.ENTER);
    }
    
    public void videoconference() {
        WebElement videoTab = driver.findElement(By.xpath("//*[@id=\"v-main-app\"]/div/div/div[2]/div/div[2]/div/div[4]"));
        
        // Dùng Javascript để cuộn phần tử lên giữa màn hình tránh bị header che
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", videoTab);
        
        try {
            // Cố gắng click bình thường trước
            videoTab.click();
        } catch (ElementClickInterceptedException e) {
            // Nếu bị chặn (Intercepted), dùng Javascript để ép click
            System.out.println("Bị chặn click tab Video, đang ép click bằng JS...");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", videoTab);
        }
    }
    
    public void enjoyVideo() {
    	driver.findElement(By.xpath("//*[@id=\"v-main-app\"]/div/div/div[3]/div/div[3]/div/div/div/div[2]/a/span")).click();
    }
}