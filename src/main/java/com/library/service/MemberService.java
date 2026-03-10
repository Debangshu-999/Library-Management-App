package com.library.service;

import com.library.model.Member;
import java.util.List;
import java.util.Optional;

public interface MemberService {
    List<Member> findAll();
    Optional<Member> findById(Long id);
    Member save(Member member);
    Member update(Long id, Member member);
    void deleteById(Long id);
}
