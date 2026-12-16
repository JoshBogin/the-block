package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import java.time.Duration
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RandomRivalBidderTest {

    private fun buyerLeadingAt(amount: Long, buyNow: Money? = null) =
        anAuction(buyNow = buyNow, bids = listOf(aBid(bidder = TheBuyer, amount = Money(amount))))

    private fun engaged(seed: Int): RandomRivalBidder =
        RandomRivalBidder(Random(seed)).also { it.respondTo(buyerLeadingAt(20_000), T0) }

    // The ceiling is private, so probe for the highest minimum bid the rival still accepts.
    private fun highestAccepted(rival: RandomRivalBidder): Money? =
        (20_000L..30_000L step 50)
            .map { buyerLeadingAt(it) }
            .lastOrNull { rival.respondTo(it, T0) != null }
            ?.minimumNextBid

    @Test
    fun `OUT-01 rival bids the minimum when the buyer leads`() {
        val move = engaged(0).respondTo(buyerLeadingAt(20_000), T0)

        assertEquals(Money(20_250), move?.amount)
    }

    @Test
    fun `OUT-02 and OUT-03 ceiling is inclusive and the rival stops above it`() {
        val rival = engaged(1)
        val ceiling = highestAccepted(rival)!!

        assertNotNull(rival.respondTo(buyerLeadingAt(ceiling.dollars - 250), T0))
        assertNull(rival.respondTo(buyerLeadingAt(ceiling.dollars - 249), T0))
    }

    @Test
    fun `OUT-04 rival does nothing without a buyer bid`() {
        val rival = RandomRivalBidder(Random(0))

        assertNull(rival.respondTo(anAuction(), T0))
        assertNull(rival.respondTo(anAuction(bids = listOf(aBid(bidder = BuyerId.SeedBidders))), T0))
    }

    @Test
    fun `OUT-04 rival does nothing when it already leads`() {
        val auction = anAuction(bids = listOf(aBid(bidder = BuyerId.Rival, amount = Money(21_000))))

        assertNull(RandomRivalBidder(Random(0)).respondTo(auction, T0))
    }

    @Test
    fun `OUT-05 rival does nothing when its delay would pass the end`() {
        val auction = buyerLeadingAt(20_000)

        assertNull(RandomRivalBidder(Random(0)).respondTo(auction, auction.schedule.endsAt - Duration.ofSeconds(2)))
    }

    @Test
    fun `OUT-06 delay is between 3 and 10 seconds`() {
        val rival = engaged(5)

        repeat(20) {
            val delay = rival.respondTo(buyerLeadingAt(20_000), T0)!!.delay
            assertTrue("delay $delay", delay >= Duration.ofSeconds(3) && delay <= Duration.ofSeconds(10))
        }
    }

    @Test
    fun `OUT-08 rival never bids at or above buy now`() {
        val rival = RandomRivalBidder(Random(0))

        assertNull(rival.respondTo(buyerLeadingAt(20_800, buyNow = Money(21_050)), T0))
    }

    @Test
    fun `OUT-08 rival bids below buy now when the minimum fits`() {
        val move = RandomRivalBidder(Random(0)).respondTo(buyerLeadingAt(20_000, buyNow = Money(20_251)), T0)

        assertEquals(Money(20_250), move?.amount)
    }

    @Test
    fun `OUT-09 same seed gives the same ceiling`() {
        assertEquals(highestAccepted(engaged(42)), highestAccepted(engaged(42)))
    }

    @Test
    fun `OUT-09 ceiling stays within 5 to 40 percent above the first bid`() {
        (0 until 30).forEach { seed ->
            val highest = highestAccepted(engaged(seed))!!
            assertTrue("seed $seed accepted $highest", highest.dollars in 21_000..28_000)
        }
    }

    @Test
    fun `OUT-09 different seeds can give different ceilings`() {
        val ceilings = (0 until 20).map { highestAccepted(engaged(it)) }.toSet()

        assertTrue(ceilings.size > 1)
    }
}
