package com.yaopro98.bihin.user;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * ユーザーテーブルのデータアクセス（SQL は resources/mapper/UserMapper.xml）
 */
@Mapper
public interface UserMapper {

    /** ログインIDでユーザーを取得する（存在しない場合は null） */
    User findByLoginId(@Param("loginId") String loginId);
}
