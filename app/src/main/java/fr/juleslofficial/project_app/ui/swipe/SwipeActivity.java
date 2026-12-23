package fr.juleslofficial.project_app.ui.swipe;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.Nullable;

import com.yuyakaido.android.cardstackview.CardStackLayoutManager;
import com.yuyakaido.android.cardstackview.CardStackListener;
import com.yuyakaido.android.cardstackview.Direction;
import com.yuyakaido.android.cardstackview.Duration;
import com.yuyakaido.android.cardstackview.SwipeAnimationSetting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import fr.juleslofficial.project_app.core.network.ApiCallback;
import fr.juleslofficial.project_app.core.network.ApiException;
import fr.juleslofficial.project_app.data.auth.MoviesRepository;
import fr.juleslofficial.project_app.data.auth.enums.MediaType;
import fr.juleslofficial.project_app.data.auth.model.Deck;
import fr.juleslofficial.project_app.data.auth.model.Discovery;
import fr.juleslofficial.project_app.databinding.ActivitySwipeBinding;
import fr.juleslofficial.project_app.ui.auth.LoginActivity;
import fr.juleslofficial.project_app.ui.base.BaseActivity;

/**
 * Pile de cartes à swiper (CardStackView = une RecyclerView) :
 * - CardAdapter : les données -> les cartes
 * - CardStackLayoutManager : dispose en pile + réglages du swipe
 * - CardStackListener (cette classe) : prévenu à chaque swipe
 *
 * Les cartes viennent de GET /deck, chaque swipe est envoyé à POST /swipes.
 * Quand il reste peu de cartes, on recharge un deck en excluant celles déjà vues (skip).
 */
public class SwipeActivity extends BaseActivity<ActivitySwipeBinding> implements CardStackListener {

    /** Extras optionnels pour choisir le deck (sinon : feel_good, films). */
    public static final String EXTRA_MOODS = "moods";         // ArrayList<String>, 1 à 3 humeurs
    public static final String EXTRA_MEDIA_TYPE = "mediaType"; // "movie" ou "tv"

    /** On recharge quand il reste ce nombre de cartes ou moins. */
    private static final int PREFETCH_THRESHOLD = 3;
    /** L'API accepte au plus 100 valeurs dans skip. */
    private static final int MAX_SKIP = 100;

    private CardStackLayoutManager manager;
    private final CardAdapter adapter = new CardAdapter();

    private List<String> moods;
    private MediaType mediaType;
    private final Set<String> seen = new LinkedHashSet<>();
    private boolean loading = false;
    private boolean exhausted = false;

    @Override
    protected ActivitySwipeBinding inflateBinding(LayoutInflater inflater) {
        return ActivitySwipeBinding.inflate(inflater);
    }

    // Écran réservé aux connectés : si la session se termine, retour au login.
    @Override
    protected boolean requiresAuth() {
        return true;
    }

    @Override
    protected Class<?> loginActivity() {
        return LoginActivity.class;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        ArrayList<String> extraMoods = getIntent().getStringArrayListExtra(EXTRA_MOODS);
        moods = extraMoods != null && !extraMoods.isEmpty() ? extraMoods : Collections.singletonList("feel_good");
        String extraType = getIntent().getStringExtra(EXTRA_MEDIA_TYPE);
        mediaType = extraType != null ? MediaType.get(extraType) : MediaType.MOVIE;

        manager = new CardStackLayoutManager(this, this);
        manager.setVisibleCount(3);
        manager.setTranslationInterval(8f);
        manager.setDirections(Direction.HORIZONTAL);
        manager.setSwipeThreshold(0.3f);
        manager.setMaxDegree(20f);

        binding.cardStack.setLayoutManager(manager);
        binding.cardStack.setAdapter(adapter);

        binding.likeButton.setOnClickListener(v -> swipe(Direction.Right));
        binding.skipButton.setOnClickListener(v -> swipe(Direction.Left));
        binding.undoButton.setOnClickListener(v -> binding.cardStack.rewind());

        loadMore();
    }

    /** Charge le prochain deck et l'ajoute derrière les cartes restantes. */
    private void loadMore() {
        if (loading || exhausted) return;
        loading = true;
        binding.loader.setVisibility(remaining() == 0 ? View.VISIBLE : View.GONE);
        binding.emptyText.setVisibility(View.GONE);

        track(services().movies().getDeck(moods, mediaType, lastSeen(), new ApiCallback<Deck>() {
            @Override
            public void onSuccess(Deck deck) {
                List<Discovery> fresh = new ArrayList<>();
                for (Discovery card : deck.getCards()) {
                    if (seen.add(card.key())) fresh.add(card);
                }
                if (fresh.isEmpty()) exhausted = true;
                adapter.addItems(fresh);
            }

            @Override
            public void onError(ApiException error) {
                showError(error);
            }

            @Override
            public void onComplete() {
                loading = false;
                binding.loader.setVisibility(View.GONE);
                updateEmptyState();
            }
        }));
    }

    /** Les MAX_SKIP dernières cartes vues, pour que l'API ne les redonne pas. */
    private List<String> lastSeen() {
        List<String> all = new ArrayList<>(seen);
        return all.subList(Math.max(0, all.size() - MAX_SKIP), all.size());
    }

    private int remaining() {
        return adapter.getItemCount() - manager.getTopPosition();
    }

    /** Swipe déclenché par un bouton (au lieu du doigt). */
    private void swipe(Direction direction) {
        if (remaining() == 0) return;
        SwipeAnimationSetting setting = new SwipeAnimationSetting.Builder()
                .setDirection(direction)
                .setDuration(Duration.Normal.duration)
                .build();
        manager.setSwipeAnimationSetting(setting);
        binding.cardStack.swipe();
    }

    /** Envoie le swipe à l'API. Un échec n'interrompt pas la pile : on prévient, c'est tout. */
    private void sendSwipe(Discovery card, Direction direction) {
        String value = direction == Direction.Right ? MoviesRepository.RIGHT
                : direction == Direction.Top ? MoviesRepository.UP
                : MoviesRepository.LEFT;

        track(services().movies().swipe(card, value, new ApiCallback<Void>() {
            @Override
            public void onSuccess(Void result) {}

            @Override
            public void onError(ApiException error) {
                showError(error);
            }
        }));
    }

    private void updateEmptyState() {
        boolean empty = remaining() <= 0 && !loading;
        binding.emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    // --- CardStackListener : les 6 méthodes sont obligatoires ---

    @Override
    public void onCardSwiped(Direction direction) {
        // getTopPosition() a déjà avancé : la carte swipée est la précédente.
        Discovery card = adapter.getItem(manager.getTopPosition() - 1);
        sendSwipe(card, direction);

        if (remaining() <= PREFETCH_THRESHOLD) loadMore();
        updateEmptyState();
    }

    // Annuler ne fait que remettre la carte : l'API n'a pas de route pour effacer un seul swipe.
    // Le nouveau swipe sur cette carte remplacera le précédent côté API.
    @Override
    public void onCardRewound() {
        updateEmptyState();
    }

    @Override public void onCardDragging(Direction direction, float ratio) {}
    @Override public void onCardCanceled() {}
    @Override public void onCardAppeared(View view, int position) {}
    @Override public void onCardDisappeared(View view, int position) {}
}
