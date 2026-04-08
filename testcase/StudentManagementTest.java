package testcase;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.LoginPage;
import pages.StudentPage;
import java.io.FileReader;
import java.io.BufferedReader;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class StudentManagementTest {
    WebDriver driver;
    LoginPage loginPage;
    StudentPage studentPage;
    JSONArray studentData;
    JSONArray updateData; 
    
    Map<String, String[]> expectedNotifications;

    @BeforeClass
    public void setup() throws Exception {
        System.out.println("KHỞI TẠO TRÌNH DUYỆT VÀ TẢI DỮ LIỆU JSON & CSV");
        System.out.println("========================================================");
        
        JSONParser parser = new JSONParser();
        JSONObject root = (JSONObject) parser.parse(new FileReader("src/students.json"));
        studentData = (JSONArray) root.get("students");

        JSONObject updateRoot = (JSONObject) parser.parse(new FileReader("src/student_update.json"));
        updateData = (JSONArray) updateRoot.get("students");
        
        expectedNotifications = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader("src/thongbao_ketqua.csv"))) {
            String line;
            br.readLine(); 
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                if (values.length >= 3) {
                    expectedNotifications.put(values[0].trim(), new String[]{values[1].trim(), values[2].trim()});
                }
            }
            System.out.println("[INFO] Đã nạp thành công dữ liệu thông báo từ CSV.");
        } catch (Exception e) {
            System.out.println("[WARNING] Lỗi đọc file CSV: " + e.getMessage());
        }

        System.out.println("[INFO] Đã nạp thành công " + studentData.size() + " học viên gốc.");
        System.out.println("[INFO] Đã nạp thành công " + updateData.size() + " học viên cập nhật.");

        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        loginPage = new LoginPage(driver);
        studentPage = new StudentPage(driver);

        System.out.println("[INFO] Đang truy cập hệ thống và đăng nhập...");
        driver.get("https://elearning.plt.pro.vn/");
        loginPage.login("test.pltsolutions@gmail.com", "plt@intern_051224");
        studentPage.goToMenu();
    }

    @Test(priority = 1)
    public void testAddAllStudents() throws InterruptedException {
        System.out.println("\n========================================================");
        System.out.println("THÊM MỚI DANH SÁCH HỌC VIÊN");
        
        int count = 1;
        for (Object obj : studentData) {
            JSONObject s = (JSONObject) obj;
            String name = (String) s.get("studentName");
            String code = (String) s.get("studentCode");
            
            String tcId = s.get("testCaseId") != null ? (String) s.get("testCaseId") : "TC_ThemThanhCong";
            
            System.out.println("[STEP " + count + "] Đang thêm học viên: " + name + " (" + code + ")");
            
            studentPage.addNewStudent(
                    name, code,
                    (String) s.get("studentEmail"), (String) s.get("studentPhone"),
                    (String) s.get("studentAddress"), (String) s.get("birthDate"), (String) s.get("gender")
                );
                
                Thread.sleep(2000); // Đợi popup nảy lên (đã tăng lên 2s)
                
                String actualTitle = "";
                String actualMessage = "";

                // Kiểm tra xem TC này là loại nào để gọi đúng hàm lấy Text
                if (tcId.contains("ThatBai") || tcId.contains("Thieu")) {
                    actualTitle = studentPage.getErrorToastTitle();
                    actualMessage = studentPage.getErrorToastMessage();
                } else {
                    actualTitle = studentPage.getSuccessToastTitle();
                    actualMessage = studentPage.getSuccessToastMessage();
                }
                
                if (expectedNotifications.containsKey(tcId)) {
                    String expectedTitle = expectedNotifications.get(tcId)[0];
                    String expectedMessage = expectedNotifications.get(tcId)[1];
                    
                    Assert.assertEquals(actualTitle, expectedTitle, "Tiêu đề thông báo KHÔNG khớp!");
                    Assert.assertEquals(actualMessage, expectedMessage, "Nội dung thông báo KHÔNG khớp!");
                    System.out.println("   => [PASS] Thông báo hiển thị chính xác: " + actualTitle);
                } else {
                    System.out.println("   => [WARNING] Không tìm thấy dữ liệu so sánh trong CSV cho: " + tcId);
                }

                // ĐÓNG POPUP TRƯỚC KHI SANG BƯỚC TIẾP THEO
                studentPage.closeSweetAlertPopup();
                
                System.out.println("   => [OK] Thao tác thêm hoàn tất!");
                count++;
            }
    }

    // --- BẮT ĐẦU: TEST TÍCH HỢP MỚI ---
    @Test(priority = 2)
    public void testStudentLoginIntegration() throws InterruptedException {
        System.out.println("\n========================================================");
        System.out.println("TEST TÍCH HỢP: ĐĂNG NHẬP BẰNG TÀI KHOẢN SINH VIÊN MỚI THÊM");

        // 1. Tìm lấy email của 1 học viên được "Thêm mới thành công" từ JSON
        String newStudentEmail = null;
        for (Object obj : studentData) {
            JSONObject s = (JSONObject) obj;
            String tcId = s.get("testCaseId") != null ? (String) s.get("testCaseId") : "TC_ThemThanhCong";
            if (tcId.equals("TC_ThemThanhCong")) {
                newStudentEmail = (String) s.get("studentEmail");
                break; // Chỉ cần lấy 1 user để test đăng nhập
            }
        }

        if (newStudentEmail == null) {
            System.out.println("[SKIP] Không có học viên nào hợp lệ để test đăng nhập.");
            return;
        }

        // 2. Đăng xuất tài khoản Admin hiện tại
        System.out.println("[INFO] Đang đăng xuất tài khoản Admin...");
        studentPage.logout(); // BẠN CẦN ĐẢM BẢO ĐÃ KHAI BÁO HÀM logout() TRONG StudentPage
        Thread.sleep(2000);

        // 3. Tiến hành đăng nhập bằng tài khoản Sinh viên mới
        System.out.println("[INFO] Thử đăng nhập bằng email SV: " + newStudentEmail);
        loginPage.login(newStudentEmail, "Plt@123456");
        Thread.sleep(3000);

        // 4. Kiểm chứng đăng nhập thành công (URL không còn ở trang login)
        String currentUrl = driver.getCurrentUrl();
        Assert.assertFalse(currentUrl.contains("login"), "Đăng nhập bằng tài khoản Sinh viên thất bại!");
        System.out.println("   => [PASS] Đăng nhập THÀNH CÔNG với quyền Sinh viên!");

        // 5. Đăng xuất tài khoản Sinh viên, đăng nhập lại Admin để chạy các TC tiếp theo
        System.out.println("[INFO] Đăng xuất Sinh viên, đăng nhập lại Admin...");
        studentPage.logout(); 
        Thread.sleep(3000);
        
        loginPage.login("test.pltsolutions@gmail.com", "plt@intern_051224");
        Thread.sleep(4000);
        
        studentPage.goToMenu();
        Thread.sleep(2000);
    }
    // --- KẾT THÚC: TEST TÍCH HỢP MỚI ---

    @Test(priority = 3)
    public void testSearchAllStudents() {
        System.out.println("\n========================================================");
        System.out.println("TÌM KIẾM HỌC VIÊN");
        studentPage.refreshPage();
        
        int count = 1;
        for (Object obj : studentData) {
            String code = (String) ((JSONObject) obj).get("studentCode");
            System.out.println("[STEP " + count + "] Tìm kiếm mã học viên: " + code);
            
            studentPage.searchStudent(code);
            Assert.assertFalse(studentPage.isNoDataFound(), "Không tìm thấy dữ liệu học viên mã: " + code);
            Assert.assertTrue(studentPage.getFirstRowText().contains(code));
            
            System.out.println("   => [OK] Đã tìm thấy dữ liệu trên bảng.");
            count++;
        }
    }

    @Test(priority = 4)
    public void testEditAllStudents() {
        System.out.println("\n========================================================");
        System.out.println("CẬP NHẬT THÔNG TIN TỪ FILE UPDATE");
        
        int count = 1;
        for (Object obj : updateData) {
            JSONObject s = (JSONObject) obj;
            String code = (String) s.get("studentCode");
            String newName = (String) s.get("studentName");
            
            System.out.println("[STEP " + count + "] Tìm và cập nhật cho mã: " + code);
            studentPage.searchStudent(code);
            
            if(studentPage.isNoDataFound()) {
                System.out.println("   => [SKIP] Không tìm thấy mã " + code + ", bỏ qua cập nhật.");
                continue;
            }
            
            System.out.println("   -> Điền dữ liệu mới: " + newName);
            studentPage.updateStudentInfo(
                newName, code,
                (String) s.get("studentEmail"), (String) s.get("studentPhone"),
                (String) s.get("studentAddress"), (String) s.get("birthDate"), (String) s.get("gender")
            );
            System.out.println("   => [OK] Cập nhật thành công!");
            count++;
        }
    }

    @Test(priority = 5)
    public void testDeleteAllStudents() {
        System.out.println("\n========================================================");
        System.out.println("XÓA DANH SÁCH HỌC VIÊN");
        studentPage.refreshPage();
        
        int count = 1;
        for (Object obj : studentData) {
            String code = (String) ((JSONObject) obj).get("studentCode");
            System.out.println("[STEP " + count + "] Tìm và xóa mã học viên: " + code);
            
            studentPage.searchStudent(code);
            
            if(studentPage.isNoDataFound()) {
                System.out.println("   => [SKIP] Bảng trống, học viên đã bị xóa từ trước.");
                continue;
            }
            
            studentPage.deleteCurrentStudent();
            System.out.println("   => [OK] Xóa thành công khỏi hệ thống!");
            count++;
        }
    }

    @AfterClass
    public void tearDown() { 
        System.out.println("\n========================================================");
        System.out.println("ĐÓNG TRÌNH DUYỆT VÀ KẾT THÚC KIỂM THỬ");
        if (driver != null) driver.quit(); 
    }
}