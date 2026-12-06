package com.fridgechef.member;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MemberMapper {

    Member findByEmail(@Param("email") String email, @Param("loginProvider") LoginProvider loginProvider);

    Member findById(@Param("id") Long id);

    int insert(Member member);
}
