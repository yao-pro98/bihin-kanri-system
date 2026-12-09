package com.yaopro98.bihin.admin;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 管理者用の貸出データアクセス（SQL は resources/mapper/AdminLoanMapper.xml）
 */
@Mapper
public interface AdminLoanMapper {

    /**
     * 貸出一覧を取得する
     *
     * @param status      ステータスで絞り込む（null なら全件）
     * @param overdueOnly true なら延滞中のみ
     * @param today       延滞判定に使う本日の日付
     */
    List<AdminLoanDto> findAll(@Param("status") String status,
                               @Param("overdueOnly") boolean overdueOnly,
                               @Param("today") LocalDate today);

    /** 1件取得する（存在しない場合は null） */
    AdminLoanDto findById(@Param("loanId") Long loanId);

    /** 承認（申請中 → 承認済） */
    int approve(@Param("loanId") Long loanId, @Param("adminId") Long adminId);

    /** 却下（申請中 → 却下） */
    int reject(@Param("loanId") Long loanId, @Param("adminId") Long adminId, @Param("reason") String reason);

    /** 貸出登録（承認済 → 貸出中） */
    int lend(@Param("loanId") Long loanId);

    /** 返却登録（貸出中 → 返却済） */
    int returnItem(@Param("loanId") Long loanId);

    /** ダッシュボードの件数（F12） */
    DashboardDto countDashboard(@Param("today") LocalDate today);
}
