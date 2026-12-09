package com.yaopro98.bihin.loan;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 貸出テーブルのデータアクセス（SQL は resources/mapper/LoanMapper.xml）
 */
@Mapper
public interface LoanMapper {

    /** 貸出申請を登録する */
    int insert(@Param("itemId") Long itemId,
               @Param("userId") Long userId,
               @Param("plannedStartDate") LocalDate plannedStartDate,
               @Param("plannedReturnDate") LocalDate plannedReturnDate,
               @Param("purpose") String purpose);

    /** 本人の貸出履歴（申請日の降順） */
    List<LoanDto> findByUserId(@Param("userId") Long userId);

    /** 申請中・承認済・貸出中の件数（R03） */
    int countActiveByUserId(@Param("userId") Long userId);

    /** 延滞中の件数（R04） */
    int countOverdueByUserId(@Param("userId") Long userId, @Param("today") LocalDate today);

    /** 同一備品で期間が重なる承認済・貸出中の件数（R05） */
    int countOverlapping(@Param("itemId") Long itemId,
                         @Param("startDate") LocalDate startDate,
                         @Param("returnDate") LocalDate returnDate);

    /** 本人の申請中の申請を取り消す（更新件数を返す） */
    int cancel(@Param("loanId") Long loanId, @Param("userId") Long userId);
}
