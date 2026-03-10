package com.library.service;

import com.library.exception.*;
import com.library.model.Member;
import com.library.repository.MemberRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;

    public MemberServiceImpl(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Override
    public List<Member> findAll() {
        return memberRepository.findAll();
    }

    @Override
    public Optional<Member> findById(Long id) {
        return memberRepository.findById(id);
    }

    @Override
    public Member save(Member member) {
        try {
            return memberRepository.save(member);
        } catch (DataAccessException e) {
            throw new MemberCreationException(e.getMessage(), e);
        }
    }

    @Override
    public Member update(Long id, Member updated) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));
        try {
            member.setName(updated.getName());
            member.setEmail(updated.getEmail());
            member.setPhone(updated.getPhone());
            return memberRepository.save(member);
        } catch (DataAccessException e) {
            throw new MemberUpdateException(e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        memberRepository.findById(id).orElseThrow(() -> new MemberNotFoundException(id));
        try {
            memberRepository.deleteById(id);
        } catch (DataAccessException e) {
            throw new MemberDeletionException(e.getMessage(), e);
        }
    }
}
