package com.fenglin.springboottest.controller;

import com.fenglin.springboottest.common.Result;
import com.fenglin.springboottest.dto.BuyRequest;
import com.fenglin.springboottest.entity.TradeOrder;
import com.fenglin.springboottest.service.TradeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 交易行接口（需登录 JWT，任意角色）。
 */
@RestController
@RequestMapping("/api/trade")
public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    /** 购买物资 */
    @PostMapping("/buy")
    public Result<TradeOrder> buy(@RequestBody BuyRequest request, HttpServletRequest httpRequest) {
        String buyer = currentUser(httpRequest);
        int quantity = request.getQuantity() == null ? 1 : request.getQuantity();
        return Result.ok(tradeService.buy(request.getItemId(), quantity, buyer));
    }

    /** 我的订单 */
    @GetMapping("/orders")
    public Result<List<TradeOrder>> orders(HttpServletRequest httpRequest,
                                            @RequestParam(defaultValue = "50") Integer limit) {
        return Result.ok(tradeService.listOrders(currentUser(httpRequest), Math.min(limit, 100)));
    }

    private String currentUser(HttpServletRequest request) {
        Object user = request.getAttribute("authUser");
        return user == null ? "unknown" : user.toString();
    }
}
