package io.github.bigb904.tradingterminal;

import io.github.bigb904.tradingterminal.model.DummyDataStore;
import io.github.bigb904.tradingterminal.model.MarketDepthRow;
import io.github.bigb904.tradingterminal.model.MarketQuote;
import io.github.bigb904.tradingterminal.model.WithdrawalRecord;
import io.github.bigb904.tradingterminal.ui.LoginStage;
import javafx.collections.ObservableList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** The logic behind the screens; none of these need a window. */
class LogicTest {

    @AfterEach
    void removeTestRequests() {
        DummyDataStore.WITHDRAWAL_RECORDS.removeIf(r -> "test".equals(r.getComments()));
    }

    @Test
    void loginNeedsTheRightUserAndCharacters() {
        int[] positions = {0, 2, 5, 7};   // q, Z, 2, G in qaZs12qG
        assertTrue(invokeMatch("CKHI000", positions, new String[]{"q", "Z", "2", "G"}));
        assertTrue(invokeMatch("ckhi000", positions, new String[]{"q", "Z", "2", "G"}), "user ID is not case sensitive");
        assertFalse(invokeMatch("SOMEONE", positions, new String[]{"q", "Z", "2", "G"}), "wrong user ID");
        assertFalse(invokeMatch("CKHI000", positions, new String[]{"q", "z", "2", "G"}), "password is case sensitive");
        assertFalse(invokeMatch("CKHI000", positions, new String[]{"q", "", "2", "G"}), "missing character");
    }

    @Test
    void ordinals() {
        assertEquals("1st", invokeOrdinal(1));
        assertEquals("2nd", invokeOrdinal(2));
        assertEquals("3rd", invokeOrdinal(3));
        assertEquals("8th", invokeOrdinal(8));
        assertEquals("11th", invokeOrdinal(11));
        assertEquals("22nd", invokeOrdinal(22));
    }

    @Test
    void pendingWithdrawalsReduceTheAvailableBalance() {
        double before = DummyDataStore.availableBalance("CKHI001");
        assertEquals(50000.00, before, 0.001);
        DummyDataStore.WITHDRAWAL_RECORDS.add(new WithdrawalRecord("CKHI001", LocalDate.now(), 20000, 0, "Cheque Delivery", "test", "In-Process"));
        assertEquals(30000.00, DummyDataStore.availableBalance("CKHI001"), 0.001);
        DummyDataStore.WITHDRAWAL_RECORDS.add(new WithdrawalRecord("CKHI001", LocalDate.now(), 40000, 0, "Cheque Delivery", "test", "In-Process"));
        assertEquals(0.0, DummyDataStore.availableBalance("CKHI001"), 0.001, "never below zero");
        assertEquals(0.0, DummyDataStore.availableBalance("NO-SUCH-ACCOUNT"), 0.001);
    }

    @Test
    void depthFollowsTheQuoteAndIsSorted() {
        MarketQuote ogdc = DummyDataStore.createProfile1Quotes().stream()
                .filter(q -> q.getScrip().equals("OGDC")).findFirst().orElseThrow();
        ObservableList<MarketDepthRow> book = DummyDataStore.depthFor(ogdc, true);
        assertEquals(10, book.size());
        assertEquals("125.25", book.get(0).buyPriceProperty().get(), "best bid starts at the last price");
        double prevBid = Double.MAX_VALUE, prevAsk = 0;
        for (MarketDepthRow row : book) {
            double bid = Double.parseDouble(row.buyPriceProperty().get());
            double ask = Double.parseDouble(row.sellPriceProperty().get());
            assertTrue(bid < ask, "bid below ask");
            assertTrue(bid < prevBid && ask > prevAsk, "levels move away from the spread");
            prevBid = bid;
            prevAsk = ask;
        }
        assertEquals(book.get(3).buyVolumeProperty().get(),
                DummyDataStore.depthFor(ogdc, true).get(3).buyVolumeProperty().get(), "same scrip, same book");
    }

    // LoginStage keeps these helpers package-private; reach them by reflection
    private static boolean invokeMatch(String user, int[] positions, String[] entered) {
        try {
            var m = LoginStage.class.getDeclaredMethod("credentialsMatch", String.class, int[].class, String[].class);
            m.setAccessible(true);
            return (boolean) m.invoke(null, user, positions, entered);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static String invokeOrdinal(int n) {
        try {
            var m = LoginStage.class.getDeclaredMethod("ordinal", int.class);
            m.setAccessible(true);
            return (String) m.invoke(null, n);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
