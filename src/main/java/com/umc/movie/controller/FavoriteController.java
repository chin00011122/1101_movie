package com.umc.movie.controller;

import com.umc.movie.dto.*;
import com.umc.movie.config.SwaggerConfig;
import com.umc.movie.interceptor.AuthInterceptor;
import com.umc.movie.service.FavoriteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequiredArgsConstructor
@RequestMapping("/favorites")
@Tag(name = "즐겨찾기")
@SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
public class FavoriteController {
    private final FavoriteService service;

    @PostMapping
    @Operation(summary = "즐겨찾기 등록", description = "내 즐겨찾기에 영화를 등록합니다. 중복 시 409 FAVORITE409_1.")
    public ResponseEntity<ApiResponse<FavoriteResponse>> create(@RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,
                                                                 @Valid @RequestBody CreateFavoriteRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.created("즐겨찾기를 등록했습니다.", service.create(memberId, request)));
    }

    @GetMapping
    @Operation(summary = "내 즐겨찾기 목록 조회")
    public ApiResponse<List<FavoriteResponse>> list(@RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId) {
        return ApiResponse.ok("즐겨찾기 목록을 조회했습니다.", service.list(memberId));
    }

    @GetMapping("/{movieId}")
    @Operation(summary = "즐겨찾기 여부 조회", description = "등록되지 않은 영화도 200과 isFavorite=false를 반환합니다.")
    public ApiResponse<FavoriteStatusResponse> status(@RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId, @PathVariable Long movieId) {
        return ApiResponse.ok("즐겨찾기 여부를 조회했습니다.", service.status(memberId, movieId));
    }

    @DeleteMapping("/{movieId}")
    @Operation(summary = "즐겨찾기 해제", description = "내 즐겨찾기를 삭제합니다. 없으면 404 FAVORITE404_1.")
    public ApiResponse<Void> delete(@RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId, @PathVariable Long movieId) {
        service.delete(memberId, movieId);
        return ApiResponse.ok("즐겨찾기를 해제했습니다.", null);
    }
}
