package com.akosnyitrai.labflow.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

public class SampleTest {

    private SampleType water;
    private SampleType syrup;
    private SamplingPoint outlet;
    private User worker;
    private Sample validSample;

    @BeforeEach
    void setUp() {
        water = new SampleType(1L, "Water", false);
        syrup = new SampleType(2L, "Syrup", true);

        outlet = new SamplingPoint(
                1L, "Water outlet A", "Main water supply"
        );

        worker = new User(
                1L, "John", "Doe", "john@example.com", Role.WORKER
        );

        validSample = new Sample(
                1L,
                syrup,
                outlet,
                "B-123",
                Instant.now(),
                worker,
                worker
        );
    }

    @Test
    void shouldAcceptWaterWithoutBatchNumber() {
        Sample sample = new Sample(
                1L,
                water,
                outlet,
                null,
                Instant.now(),
                worker,
                worker
        );

        assertNull(sample.getBatchNumber());
    }

    @Test
    void shouldRejectWaterWithBatchNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample(
                        1L,
                        water,
                        outlet,
                        "B-123",
                        Instant.now(),
                        worker,
                        worker
                )
        );
    }

    @Test
    void shouldAcceptSyrupWithBatchNumber() {
        assertEquals("B-123", validSample.getBatchNumber());
    }

    @Test
    void shouldRejectSyrupWithoutBatchNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Sample(
                        1L,
                        syrup,
                        outlet,
                        null,
                        Instant.now(),
                        worker,
                        worker
                )
        );
    }

    @Test
    void shouldRejectSyrupWithEmptyBatchNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Sample(
                        1L,
                        syrup,
                        outlet,
                        "",
                        Instant.now(),
                        worker,
                        worker
                )
        );
    }

    @Test
    void shouldRejectSyrupWithBlankBatchNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Sample(
                        1L,
                        syrup,
                        outlet,
                        "  ",
                        Instant.now(),
                        worker,
                        worker
                )
        );
    }

    @Test
    void shouldAutomaticallyAssignRegistrationTimestamp() {
        assertNotNull(validSample.getRegisteredAt());
    }

    @Test
    void shouldAssignRegisteredStatusToNewSample() {
        assertEquals(SampleStatus.REGISTERED, validSample.getStatus());
    }

    @Test
    void shouldStartProcessingRegisteredSample() {
        validSample.startProcessing();
        assertEquals(SampleStatus.IN_PROGRESS, validSample.getStatus());
    }

    @Test
    void shouldRejectStartingSampleTwice() {
        validSample.startProcessing();
        assertThrows(
                IllegalStateException.class,
                () -> validSample.startProcessing()
        );
    }

    @Test
    void shouldCompleteSampleInProgress() {
        validSample.startProcessing();
        validSample.completeProcessing();
        assertEquals(SampleStatus.COMPLETED, validSample.getStatus());
    }

    @Test
    void shouldRejectCompletingRegisteredSample() {
        assertThrows(
                IllegalStateException.class,
                () -> validSample.completeProcessing());
    }

    @Test
    void shouldRejectCompletingSampleTwice() {
        validSample.startProcessing();
        validSample.completeProcessing();

        assertThrows(
                IllegalStateException.class,
                () -> validSample.completeProcessing());
    }

    @Test
    void shouldReopenCompletedSample() {
        validSample.startProcessing();
        validSample.completeProcessing();
        validSample.reopen();
        assertEquals(SampleStatus.IN_PROGRESS, validSample.getStatus());
    }

    @Test
    void shouldRejectReopeningSampleTwice() {
        validSample.startProcessing();
        validSample.completeProcessing();
        validSample.reopen();
        assertThrows(
                IllegalStateException.class,
                () -> validSample.reopen()
        );
    }

    @Test
    void shouldRejectReopeningRegisteredSample() {
        assertThrows(
                IllegalStateException.class,
                () -> validSample.reopen());
    }

    @Test
    void shouldRejectReopeningSampleInProgress() {
        validSample.startProcessing();

        assertThrows(
                IllegalStateException.class,
                () -> validSample.reopen()
        );
    }

    @Test
    void shouldCompleteReopenedSample() {
        validSample.startProcessing();
        validSample.completeProcessing();

        validSample.reopen();
        assertEquals(SampleStatus.IN_PROGRESS, validSample.getStatus());

        validSample.completeProcessing();
        assertEquals(SampleStatus.COMPLETED, validSample.getStatus());
    }

    @Test
    void shouldApproveCompletedSample() {
        validSample.startProcessing();
        validSample.completeProcessing();
        validSample.approve();

        assertEquals(SampleStatus.APPROVED, validSample.getStatus());
    }

    @Test
    void shouldRejectApprovingRegisteredSample() {
        assertThrows(
                IllegalStateException.class,
                () -> validSample.approve()
        );
    }

    @Test
    void shouldRejectApprovingSampleInProgress() {
        validSample.startProcessing();

        assertEquals(SampleStatus.IN_PROGRESS, validSample.getStatus());
        assertThrows(
                IllegalStateException.class,
                () -> validSample.approve()
        );
    }

    @Test
    void shouldRejectApprovingSampleTwice() {
        validSample.startProcessing();
        validSample.completeProcessing();
        validSample.approve();

        assertEquals(SampleStatus.APPROVED, validSample.getStatus());
        assertThrows(
                IllegalStateException.class,
                () -> validSample.approve()
        );
    }

    @Test
    void shouldRejectReopeningApprovedSample() {
        validSample.startProcessing();
        validSample.completeProcessing();
        validSample.approve();

        assertEquals(SampleStatus.APPROVED, validSample.getStatus());
        assertThrows(
                IllegalStateException.class,
                () -> validSample.reopen()
        );
    }

    @Test
    void shouldCancelRegisteredSample() {
        validSample.cancel();
        assertEquals(SampleStatus.CANCELLED, validSample.getStatus());
    }

    @Test
    void shouldCancelSampleInProgress() {
        validSample.startProcessing();
        assertEquals(SampleStatus.IN_PROGRESS, validSample.getStatus());

        validSample.cancel();
        assertEquals(SampleStatus.CANCELLED, validSample.getStatus());
    }

    @Test
    void shouldRejectCancellingCompletedSample() {
        validSample.startProcessing();
        validSample.completeProcessing();

        assertEquals(SampleStatus.COMPLETED, validSample.getStatus());
        assertThrows(
                IllegalStateException.class,
                () -> validSample.cancel()
        );
    }

    @Test
    void shouldRejectCancellingApprovedSample() {
        validSample.startProcessing();
        validSample.completeProcessing();
        validSample.approve();

        assertEquals(SampleStatus.APPROVED, validSample.getStatus());
        assertThrows(
                IllegalStateException.class,
                () -> validSample.cancel()
        );
    }

    @Test
    void shouldRejectCancellingSampleTwice() {
        validSample.cancel();

        assertEquals(SampleStatus.CANCELLED, validSample.getStatus());
        assertThrows(
                IllegalStateException.class,
                () -> validSample.cancel()
        );
    }
}