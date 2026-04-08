package testcase;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.AssignmentPage;
import pages.LoginPage;

import java.io.FileReader;
import java.time.Duration;
import java.util.List;

public class AssignmentManagementTest {
    WebDriver driver;
    LoginPage loginPage;
    AssignmentPage assignmentPage;
    
    JSONObject rootData;
    JSONArray questionDataList;
    String assignmentNameFromJson;

    @BeforeClass
    public void setup() throws Exception {
        System.out.println("KHỞI TẠO TRÌNH DUYỆT & ĐỌC DỮ LIỆU JSON");
        
        JSONParser parser = new JSONParser();
        rootData = (JSONObject) parser.parse(new FileReader("src/assignments.json"));
        
        assignmentNameFromJson = (String) rootData.get("assignment_name");
        questionDataList = (JSONArray) rootData.get("questions");

        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        loginPage = new LoginPage(driver);
        assignmentPage = new AssignmentPage(driver);

        driver.get("https://elearning.plt.pro.vn/");
        loginPage.login("test.pltsolutions@gmail.com", "plt@intern_051224");
        assignmentPage.goToMenu();
    }

    @Test(priority = 1, description = "Phần 1: Thêm mới bài tập với dữ liệu từ JSON")
    @SuppressWarnings("unchecked")
    public void testPart1_CreateAssignment() throws InterruptedException {
        System.out.println("\n--- BẮT ĐẦU PHẦN 1: THÊM MỚI BÀI TẬP ---");
        System.out.println("Đang tạo bài tập: " + assignmentNameFromJson);
        
        assignmentPage.clickAddNewButton(); 
        assignmentPage.fillAssignmentName(assignmentNameFromJson); 
        
        assignmentPage.uploadAvatar("D:\\PLT.png"); 
        
        for (int i = 0; i < questionDataList.size(); i++) {
            JSONObject qData = (JSONObject) questionDataList.get(i);
            String qContent = (String) qData.get("question_content");
            List<String> answers = (List<String>) qData.get("answers");
            int correctIndex = ((Long) qData.get("correct_index")).intValue();
            
            System.out.println("Đang nhập Câu hỏi số " + (i + 1) + "...");
            assignmentPage.clickAddQuestionBlock(); 
            assignmentPage.fillQuestionAndAnswers(i + 1, qContent, answers, correctIndex); 
        }
        
        assignmentPage.clickSubmitAssignment();
        assignmentPage.clickConfirmSwal();
        
        Thread.sleep(500); 
        System.out.println("=> Đã lưu thành công bài tập vào cơ sở dữ liệu!");
    }

    @Test(priority = 2, description = "Phần 2: Mở bài tập vừa thêm và so sánh JSON")
    public void testPart2_CompareData() throws InterruptedException {
        System.out.println("\n--- BẮT ĐẦU PHẦN 2: SO SÁNH DỮ LIỆU ---");
        
        // Quay về menu quản lý
        assignmentPage.goToMenu();
        System.out.println("Truy cập Edit bài tập: " + assignmentNameFromJson);
        
        // Click nút Edit của bài tập vừa tạo
        assignmentPage.clickEditByAssignmentName(assignmentNameFromJson);
        
        System.out.println("\n================ KẾT QUẢ SO SÁNH ================");
        
        // Mở từng câu hỏi để so sánh
        for (int i = 0; i < questionDataList.size(); i++) {
            JSONObject expectedData = (JSONObject) questionDataList.get(i);
            String expectedContent = (String) expectedData.get("question_content");
            
            String actualContent = assignmentPage.getQuestionContent(i + 1);
            String actPrint = actualContent != null ? actualContent : "null";
            
            // Kiểm tra trạng thái PASS/FAIL
            boolean isPass = expectedContent.equals(actPrint);
            String status = isPass ? "✅ PASS" : "❌ FAIL";
            
            // In dữ liệu theo dạng khối dọc, không cắt chữ
            System.out.println("-------------------------------------------------");
            System.out.println("CÂU HỎI SỐ " + (i + 1));
            System.out.println("Trạng thái : " + status);
            System.out.println("🎯 Mong đợi   : " + expectedContent);
            System.out.println("💻 Thực tế    : " + actPrint);
            
            // Chạy assert để TestNG ghi nhận lỗi nếu có
            Assert.assertEquals(actPrint, expectedContent, "Nội dung câu hỏi " + (i + 1) + " không khớp!");
        }
        
        System.out.println("=================================================");
        System.out.println("🎉 So sánh thành công 100% dữ liệu!");
    }

    @AfterClass
    public void tearDown() {
        System.out.println("\n========================================================");
        System.out.println("ĐÓNG TRÌNH DUYỆT VÀ KẾT THÚC KIỂM THỬ");
        if (driver != null) driver.quit();
    }
}