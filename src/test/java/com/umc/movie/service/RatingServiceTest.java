package com.umc.movie.service;

import com.umc.movie.dto.CreateRatingRequest;
import com.umc.movie.dto.UpdateRatingRequest;
import com.umc.movie.entity.Member;
import com.umc.movie.entity.Rating;
import com.umc.movie.exception.ApiException;
import com.umc.movie.repository.MemberRepository;
import com.umc.movie.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {
    @Mock RatingRepository ratings;
    @Mock MemberRepository members;
    @InjectMocks RatingService service;

    @Test void duplicateMovieRatingReturnsRATING409_1() {
        when(members.findById(1L)).thenReturn(Optional.of(mock(Member.class)));
        when(ratings.existsByMember_MemberIdAndMovieId(1L, 550L)).thenReturn(true);
        ApiException error = assertThrows(ApiException.class,
                () -> service.create(1L, new CreateRatingRequest(550L, 5, "좋았다")));
        assertEquals("RATING409_1", error.getCode());
        verify(ratings, never()).saveAndFlush(any());
    }

    @Test void updatingAnotherMembersRatingReturnsRATING403_1() {
        Member owner = mock(Member.class);
        when(owner.getMemberId()).thenReturn(2L);
        Rating rating = Rating.builder().member(owner).movieId(550L).score(4).comment(null).build();
        when(ratings.findById(10L)).thenReturn(Optional.of(rating));
        ApiException error = assertThrows(ApiException.class,
                () -> service.update(1L, 10L, new UpdateRatingRequest(5, "수정")));
        assertEquals("RATING403_1", error.getCode());
        assertEquals(4, rating.getScore());
    }
}
