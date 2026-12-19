package com.fridgechef.shopping;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ShoppingItemMapper {

    /** 회원의 장보기 목록. 안 산 항목 먼저, 그 안에서는 최근에 담은 순 */
    List<ShoppingItem> findByMemberId(@Param("memberId") Long memberId);

    int countByMemberId(@Param("memberId") Long memberId);

    /** 아직 안 산(체크 안 한) 항목의 이름들. 같은 재료를 두 번 담지 않게 확인할 때 쓴다 */
    List<String> findUncheckedNames(@Param("memberId") Long memberId);

    ShoppingItem findByIdAndMemberId(@Param("id") Long id, @Param("memberId") Long memberId);

    int insert(ShoppingItem item);

    /** checked: 체크 1, 해제 0 */
    int updateChecked(@Param("id") Long id, @Param("memberId") Long memberId, @Param("checked") int checked);

    int deleteByIdAndMemberId(@Param("id") Long id, @Param("memberId") Long memberId);

    int deleteChecked(@Param("memberId") Long memberId);
}
