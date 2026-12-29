package com.app.production.fundRequest;

import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.common.PageResponse;
import com.app.production.common.Paging;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.notification.services.SendNotification;
import com.app.production.staff.Staff;
import com.app.production.staff.StaffRepository;
import com.app.production.staff.enums.StaffRole;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fund-requests")
@RequiredArgsConstructor
public class FundRequestController {
    private final FundRequestRepository requests;
    private final StaffRepository staff;
    private final NotifyRoles notifyRoles;
    private final SendNotification sendNotification;

    public record Create(@NotNull FundRequestType type,
                         @NotNull @DecimalMin("0.01") BigDecimal amount,
                         @NotBlank @Size(max = 1000) String description,
                         @Size(max = 180) String reference,
                         @Size(max = 500) @Pattern(regexp = "^https://.+") String proofUrl) {}

    public record Respond(@NotNull Boolean approve,
                          @DecimalMin("0.01") BigDecimal amount,
                          @Size(max = 500) String receiptUrl,
                          @Size(max = 500) String reason) {}

    public record Response(Long id, Long requesterId, String requesterName, FundRequestType type, BigDecimal amount,
                           String description, String reference, String proofUrl, FundRequestStatus status,
                           BigDecimal paidAmount, String receiptUrl, String rejectionReason, String respondedBy,
                           LocalDateTime createdAt, LocalDateTime respondedAt) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Response create(@Valid @RequestBody Create body, Principal principal) {
        Staff me = current(principal);
        FundRequest request = new FundRequest();
        request.setRequester(me);
        request.setType(body.type());
        request.setAmount(body.amount());
        request.setDescription(body.description().trim());
        request.setReference(body.reference());
        request.setProofUrl(body.proofUrl());
        requests.save(request);
        notifyRoles.send(new StaffRole[] {StaffRole.ACCOUNTANT}, "New fund request",
            me.getFullName() + " is asking for money (" + body.type().name().toLowerCase() + ").",
            "FUND_REQUEST", request.getId());
        return response(request);
    }

    /** The MD and accountant see every request; everyone else sees their own. */
    @GetMapping
    @Transactional(readOnly = true)
    public PageResponse<Response> search(FundRequestSearchCriteria c, Principal principal) {
        Staff me = current(principal);
        var page = requests.findAll((root, query, builder) -> {
            List<Predicate> p = new ArrayList<>();
            if (!reviews(me)) p.add(builder.equal(root.get("requester").get("id"), me.getId()));
            if (c.getSearch() != null && !c.getSearch().isBlank()) {
                String like = Paging.like(c.getSearch());
                p.add(builder.or(
                    builder.like(builder.lower(root.get("requester").get("fullName")), like),
                    builder.like(builder.lower(root.get("description")), like),
                    builder.like(builder.lower(root.get("reference")), like)));
            }
            if (c.getType() != null) p.add(builder.equal(root.get("type"), c.getType()));
            if (c.getStatus() != null) p.add(builder.equal(root.get("status"), c.getStatus()));
            if (c.getFromDate() != null) {
                p.add(builder.greaterThanOrEqualTo(root.get("createdAt"), c.getFromDate().atStartOfDay()));
            }
            if (c.getToDate() != null) {
                p.add(builder.lessThan(root.get("createdAt"), c.getToDate().plusDays(1).atStartOfDay()));
            }
            return builder.and(p.toArray(Predicate[]::new));
        }, Paging.pageable(c, Set.of("id", "createdAt")));
        return PageResponse.of(page, this::response);
    }

    @PatchMapping("/{id}/respond")
    @PreAuthorize("hasAnyRole('MD', 'ACCOUNTANT')")
    @Transactional
    public Response respond(@PathVariable Long id, @Valid @RequestBody Respond body, Principal principal) {
        Staff me = current(principal);
        FundRequest request = requests.findById(id)
            .orElseThrow(() -> new NotFoundException("Fund request not found"));
        if (request.getStatus() != FundRequestStatus.PENDING) {
            throw new BadRequestException("This request has already been answered");
        }
        if (me.getRole() != StaffRole.MD && request.getRequester().getId().equals(me.getId())) {
            throw new BadRequestException("Someone else must answer your own request");
        }
        if (body.approve()) {
            if (body.amount() == null) throw new BadRequestException("Enter the amount sent");
            if (body.receiptUrl() == null || !body.receiptUrl().startsWith("https://")) {
                throw new BadRequestException("Upload the receipt of the money sent");
            }
            request.setStatus(FundRequestStatus.PAID);
            request.setPaidAmount(body.amount());
            request.setReceiptUrl(body.receiptUrl());
        } else {
            if (body.reason() == null || body.reason().isBlank()) {
                throw new BadRequestException("Give a reason for rejecting");
            }
            request.setStatus(FundRequestStatus.REJECTED);
            request.setRejectionReason(body.reason().trim());
        }
        request.setRespondedBy(me.getFullName());
        request.setRespondedAt(LocalDateTime.now());

        String title = body.approve() ? "Fund request paid" : "Fund request rejected";
        Staff requester = request.getRequester();
        sendNotification.send(requester, title, body.approve()
            ? "Your request has been paid." : "Your request was rejected: " + request.getRejectionReason(),
            "FUND_REQUEST", request.getId());
        // With no other roles listed, this reaches the MD only.
        if (requester.getRole() != StaffRole.MD) {
            notifyRoles.send(new StaffRole[0], title, "The request from " + requester.getFullName() + " was "
                + (body.approve() ? "paid." : "rejected."), "FUND_REQUEST", request.getId());
        }
        return response(request);
    }

    private Staff current(Principal principal) {
        return staff.findByEmailIgnoreCase(principal.getName())
            .orElseThrow(() -> new NotFoundException("Staff account not found"));
    }

    private static boolean reviews(Staff member) {
        return member.getRole() == StaffRole.MD || member.getRole() == StaffRole.ACCOUNTANT;
    }

    private Response response(FundRequest r) {
        return new Response(r.getId(), r.getRequester().getId(), r.getRequester().getFullName(), r.getType(),
            r.getAmount(), r.getDescription(), r.getReference(), r.getProofUrl(), r.getStatus(), r.getPaidAmount(),
            r.getReceiptUrl(), r.getRejectionReason(), r.getRespondedBy(), r.getCreatedAt(), r.getRespondedAt());
    }
}
