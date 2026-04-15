package com.example.SAFE.controller;

import com.example.SAFE.entity.User;
import com.example.SAFE.model.CheeringMessage;
import com.example.SAFE.model.Donation;
import com.example.SAFE.service.CheeringService;
import com.example.SAFE.service.DonationService;
import com.example.SAFE.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
public class HomeController {

    private final UserService userService;
    private final CheeringService cheeringService;
    private final DonationService donationService;

    public HomeController(UserService userService, CheeringService cheeringService, DonationService donationService) {
        this.userService = userService;
        this.cheeringService = cheeringService;
        this.donationService = donationService;
    }

    // -----------------------------------------------------------------
    // 1. 메인 페이지 및 기본 내비게이션
    // -----------------------------------------------------------------

    @GetMapping("/")
    public String index(Model model, HttpSession session) {
        model.addAttribute("title", "SAFE");
        String loggedInUser = userService.getLogInUsername(session);
        model.addAttribute("loggedInUser", loggedInUser);

        long cheerCount = cheeringService.getTotalCheerCount();
        model.addAttribute("cheerCount", cheerCount);

        return "index";
    }

    // -----------------------------------------------------------------
    // 2. 후원 기능 (GET 및 POST 처리)
    // -----------------------------------------------------------------

    @GetMapping("/donate")
    public String donatePage(Model model, HttpSession session) {
        String loggedInUser = userService.getLogInUsername(session);
        if (loggedInUser == null || loggedInUser.isEmpty()) {
            return "redirect:/login";
        }
        model.addAttribute("title", "후원 대상 선택");
        model.addAttribute("loggedInUser", loggedInUser);
        return "donate";
    }

    // 후원 대상 선택 -> 금액 입력 페이지로 이동 (process-donation.html)
    @PostMapping("/process-donation")
    public String processDonation(@RequestParam("target") String target,
                                  Model model,
                                  HttpSession session) {

        String loggedInUser = userService.getLogInUsername(session);
        if (loggedInUser == null || loggedInUser.isEmpty()) {
            return "redirect:/login";
        }

        String targetName = "";
        if ("firefighter".equals(target)) {
            targetName = "소방관";
        } else if ("police".equals(target)) {
            targetName = "경찰관";
        } else {
            return "redirect:/donate";
        }

        model.addAttribute("targetType", target);
        model.addAttribute("targetName", targetName);
        model.addAttribute("loggedInUser", loggedInUser);
        model.addAttribute("title", targetName + " 후원하기");

        return "process-donation";
    }

    // ★ 최종 DB 저장 및 리다이렉션 처리 (POST) ★
    @PostMapping("/donation-confirm")
    public String confirmDonation(@RequestParam("targetType") String targetType,
                                  @RequestParam("amount") int amount,
                                  HttpSession session,
                                  RedirectAttributes rttr) {

        String loggedInUser = userService.getLogInUsername(session);
        if (loggedInUser == null || loggedInUser.isEmpty()) {
            return "redirect:/login";
        }

        // DB 저장에 필요한 추가 인자를 임시로 설정
        String donorEmail = "unknown@example.com";
        String paymentMethod = "Card";

        // 1. DB에 후원 내역 저장 (5개 인자 전달)
        donationService.saveDonation(
                loggedInUser,
                amount,
                targetType,
                donorEmail,
                paymentMethod
        );

        // 2. 완료 페이지로 전달할 데이터를 RedirectAttributes에 담음
        String targetName = "";
        if ("firefighter".equals(targetType)) {
            targetName = "소방관";
        } else if ("police".equals(targetType)) {
            targetName = "경찰관";
        } else {
            targetName = "미지정";
        }

        rttr.addFlashAttribute("finalTargetName", targetName);
        rttr.addFlashAttribute("finalAmount", amount);

        // 3. 완료 화면 GET 요청으로 리다이렉션
        return "redirect:/donation-completed";
    }

    // ★ 후원 완료 페이지 렌더링 (GET) ★
    @GetMapping("/donation-completed")
    public String showDonationCompleted(Model model, HttpSession session) {

        String loggedInUser = userService.getLogInUsername(session);

        if (!model.containsAttribute("finalTargetName")) {
            return "redirect:/mypage";
        }

        model.addAttribute("title", "후원 완료");
        model.addAttribute("successMsg", "따뜻한 마음을 전달해 주셔서 진심으로 감사드립니다.");
        model.addAttribute("targetName", model.getAttribute("finalTargetName"));
        model.addAttribute("finalAmount", model.getAttribute("finalAmount"));
        model.addAttribute("loggedInUser", loggedInUser);

        // 소문자로 수정된 부분 반영
        return "donation-complete";
    }


    // -----------------------------------------------------------------
    // 3. 계정 관련 기능
    // -----------------------------------------------------------------
    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("title", "로그인");
        return "login";
    }

    @PostMapping("/login")
    public String loginProcess(@RequestParam String username,
                               @RequestParam String password,
                               HttpSession session) {
        boolean success = userService.login(username, password, session);
        return success ? "redirect:/" : "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        userService.logout(session);
        return "redirect:/login";
    }

    @GetMapping("/signup")
    public String signup(Model model) {
        model.addAttribute("title", "회원가입");
        return "signup";
    }

    @PostMapping("/signup")
    public String signupProcess(@RequestParam String username,
                                @RequestParam String password,
                                @RequestParam String passwordConfirm,
                                @RequestParam String email) {

        if (!password.equals(passwordConfirm)) {
            return "redirect:/signup";
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);

        boolean success = userService.registerUser(user);

        return success ? "redirect:/login" : "redirect:/signup";
    }

    // -----------------------------------------------------------------
    // 4. 응원하기 기능 (GET 요청만 포함)
    // -----------------------------------------------------------------

    @GetMapping("/cheer")
    public String cheerPage(Model model, HttpSession session) {
        String loggedInUser = userService.getLogInUsername(session);

        if (loggedInUser == null || loggedInUser.isEmpty()) {
            return "redirect:/login";
        }

        model.addAttribute("title", "응원 대상 선택");
        model.addAttribute("loggedInUser", loggedInUser);
        return "cheer-select";
    }

    @PostMapping("/write-message")
    public String writeMessage(@RequestParam("target") String target,
                               Model model,
                               HttpSession session) {

        String loggedInUser = userService.getLogInUsername(session);
        if (loggedInUser == null || loggedInUser.isEmpty()) {
            return "redirect:/login";
        }

        String targetName = "";
        if ("firefighter".equals(target)) {
            targetName = "소방관";
        } else if ("police".equals(target)) {
            targetName = "경찰관";
        } else if ("volunteer".equals(target)) {
            targetName = "자원봉사자";
        } else {
            return "redirect:/cheer";
        }

        model.addAttribute("targetType", target);
        model.addAttribute("targetName", targetName);
        model.addAttribute("loggedInUser", loggedInUser);
        model.addAttribute("title", targetName + " 응원 편지 쓰기");

        return "cheer-write";
    }

    // -----------------------------------------------------------------
    // 5. 봉사신청 기능
    // -----------------------------------------------------------------
    @GetMapping("/volunteer")
    public String volunteerPage(Model model, HttpSession session) {
        String loggedInUser = userService.getLogInUsername(session);

        if (loggedInUser == null || loggedInUser.isEmpty()) {
            return "redirect:/login";
        }

        model.addAttribute("title", "봉사 사이트 선택");
        model.addAttribute("loggedInUser", loggedInUser);
        model.addAttribute("sites", getVolunteerSites());

        return "volunteer-select";
    }

    private List<VolunteerSite> getVolunteerSites() {
        List<VolunteerSite> sites = new ArrayList<>();
        sites.add(new VolunteerSite("1365 자원봉사포털", "전국 단위 봉사 활동 정보 제공", "https://www.1365.go.kr/"));
        sites.add(new VolunteerSite("VMS 사회복지자원봉사인증관리", "사회복지 봉사활동 실적 인증 및 관리", "https://www.vms.or.kr/"));
        sites.add(new VolunteerSite("해피빈 공감펀딩", "공익 캠페인 및 기부 참여", "https://happybean.naver.com/"));

        return sites;
    }

    private static class VolunteerSite {
        private String name;
        private String description;
        private String url;

        public VolunteerSite(String name, String description, String url) {
            this.name = name;
            this.description = description;
            this.url = url;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getUrl() { return url; }
    }

    // -----------------------------------------------------------------
    // 6. 마이페이지 기능
    // -----------------------------------------------------------------

    @GetMapping("/mypage")
    public String myPage(Model model, HttpSession session) {
        String loggedInUser = userService.getLogInUsername(session);

        if (loggedInUser == null || loggedInUser.isEmpty()) {
            return "redirect:/login";
        }

        model.addAttribute("title", "마이페이지");
        model.addAttribute("loggedInUser", loggedInUser);

        List<Donation> donationList = donationService.getDonationsByUser(loggedInUser);
        model.addAttribute("donationList", donationList);

        List<CheeringMessage> cheerList = cheeringService.getCheeringMessagesBySender(loggedInUser);
        model.addAttribute("cheerList", cheerList);

        return "mypage";
    }

    // 🟢 FAQ 페이지 매핑
    @GetMapping("/about/faq")
    public String faq(Model model) {
        model.addAttribute("title", "자주 묻는 질문");
        // 로그인 유저 정보가 필요한 경우 추가
        // model.addAttribute("loggedInUser", "userA");
        return "faq"; // templates/faq.html 렌더링
    }
}