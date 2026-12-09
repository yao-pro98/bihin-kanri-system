package com.yaopro98.bihin.user;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * ユーザーテーブルのデータアクセス（SQL は resources/mapper/UserMapper.xml）
 */
@Mapper
public interface UserMapper {

    /** ログインIDでユーザーを取得する（存在しない場合は null） */
    User findByLoginId(@Param("loginId") String loginId);

    /** ユーザーIDで取得する（存在しない場合は null） */
    User findById(@Param("userId") Long userId);

    /** ユーザー一覧（ロール → ログインID 順） */
    List<User> findAll();

    /** ユーザーを登録する */
    int insert(@Param("loginId") String loginId,
               @Param("passwordHash") String passwordHash,
               @Param("userName") String userName,
               @Param("role") String role);

    /** 氏名・ロール・有効フラグを更新する */
    int update(@Param("userId") Long userId,
               @Param("userName") String userName,
               @Param("role") String role,
               @Param("isActive") boolean isActive);

    /** パスワードを更新する */
    int updatePassword(@Param("userId") Long userId, @Param("passwordHash") String passwordHash);
}
