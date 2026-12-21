package com.study.qna.application;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.study.qna.application.dto.request.vote.VoteCreateRequest;
import com.study.qna.domain.Answer;
import com.study.qna.domain.Vote;
import com.study.qna.domain.exception.VoteAlreadyExistsException;
import com.study.qna.infrastructure.AnswerRepository;
import com.study.qna.infrastructure.VoteRepository;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
@DisplayName("QnA VoteService")
class VoteServiceTest {

  @Mock VoteRepository voteRepository;
  @Mock AnswerRepository answerRepository;
  @InjectMocks VoteService voteService;

  @Test
  @DisplayName("a concurrent duplicate vote is reported as VoteAlreadyExistsException")
  void duplicateVoteRaceIsTranslatedToVoteAlreadyExists() {
    Long answerId = 1L;
    Long userId = 2L;
    Answer answer = org.mockito.Mockito.mock(Answer.class);
    when(answerRepository.findById(answerId)).thenReturn(Optional.of(answer));
    when(voteRepository.findByAnswer_IdAndUserId(answerId, userId)).thenReturn(Optional.empty());
    DataIntegrityViolationException violation =
        new DataIntegrityViolationException("uq_vote_answer_user");
    lenient().when(voteRepository.save(any(Vote.class))).thenThrow(violation);
    lenient().when(voteRepository.saveAndFlush(any(Vote.class))).thenThrow(violation);

    assertThatThrownBy(
            () -> voteService.createVote(answerId, new VoteCreateRequest("UPVOTE"), userId))
        .isInstanceOf(VoteAlreadyExistsException.class);
  }
}
