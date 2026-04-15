package com.example.SAFE.controller;

import com.example.SAFE.service.CheeringService;
import com.example.SAFE.service.DonationService;
import org.springframework.stereotype.Controller;
// Model, GetMapping import는 다른 메서드가 사용할 가능성을 위해 남겨두거나,
// IDE가 자동으로 정리하도록 두는 것이 좋습니다. (현재 코드에서는 사용되지 않지만)
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ActionController {

    private final DonationService donationService;
    private final CheeringService cheeringService;

    public ActionController(DonationService donationService, CheeringService cheeringService) {
        this.donationService = donationService;
        this.cheeringService = cheeringService;
    }

    // ✍️ 응원글 처리 POST 요청
    @PostMapping("/send-message")
    public String handleCheer(
            @SessionAttribute(name = "loggedInUser", required = false) String loggedInUser,
            @RequestParam("messageContent") String messageContent,
            @RequestParam("targetType") String targetType,
            RedirectAttributes redirectAttributes) {

        if (loggedInUser == null) {
            redirectAttributes.addFlashAttribute("errorMsg", "로그인이 필요합니다.");
            return "redirect:/login";
        }

        if (messageContent.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMsg", "응원 메시지를 입력해주세요.");
            return "redirect:/cheer";
        }

        cheeringService.saveCheeringMessage(loggedInUser, messageContent.trim(), targetType);
        redirectAttributes.addFlashAttribute("successMsg", "응원글이 성공적으로 등록되었습니다!");

        return "cheer-complete";
    }
}