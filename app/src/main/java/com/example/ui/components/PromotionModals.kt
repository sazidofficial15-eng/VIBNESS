package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PaymentMethod
import com.example.model.PromotionDraft
import com.example.model.PromotionInfo
import com.example.model.VIBNESS_SEND_MONEY_NUMBER
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BkashMagenta
import com.example.ui.theme.BkashMagentaDark
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceBlueTint
import com.example.ui.theme.MintTeal
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.NagadOrangeDark
import com.example.ui.theme.OceanCobalt
import com.example.ui.theme.RocketPurple
import com.example.ui.theme.RocketPurpleDark
import com.example.ui.theme.RoseError
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UpayBlue
import com.example.ui.theme.UpayBlueDark
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromotionFlowModal(
    draft: PromotionDraft,
    onDismiss: () -> Unit,
    onUpdateDuration: (Int) -> Unit,
    onUpdateBudget: (Int) -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onBackToSetup: () -> Unit,
    onSubmitPayment: (senderPhone: String, transactionId: String) -> Unit,
    onCopiedNumber: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    BackHandler {
        when {
            draft.submittedInfo != null -> onDismiss()
            draft.selectedMethod != null -> onBackToSetup()
            else -> onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = TextPrimary
    ) {
        when {
            draft.submittedInfo != null -> {
                PromotionReceiptContent(
                    info = draft.submittedInfo,
                    postSnippet = draft.post.title.ifBlank { draft.post.caption },
                    onDone = onDismiss
                )
            }
            draft.selectedMethod != null -> {
                SendMoneyInstructionsContent(
                    draft = draft,
                    method = draft.selectedMethod,
                    onBack = onBackToSetup,
                    onCopiedNumber = onCopiedNumber,
                    onSubmitPayment = onSubmitPayment
                )
            }
            else -> {
                PromotionSetupContent(
                    draft = draft,
                    onDismiss = onDismiss,
                    onUpdateDuration = onUpdateDuration,
                    onUpdateBudget = onUpdateBudget,
                    onSelectPaymentMethod = onSelectPaymentMethod
                )
            }
        }
    }
}

@Composable
private fun PromotionSetupContent(
    draft: PromotionDraft,
    onDismiss: () -> Unit,
    onUpdateDuration: (Int) -> Unit,
    onUpdateBudget: (Int) -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
            .testTag("promotion_setup_modal"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(OceanCobalt.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = AuroraCyan)
                }
                Column {
                    Text(
                        text = "Promote Post",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = draft.post.title.ifBlank { draft.post.caption.ifBlank { "Selected Post" } },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = "Close promotion setup", tint = TextSecondary)
            }
        }

        // Duration & Budget Sliders
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SlateCard,
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Campaign Duration", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(
                        "${draft.durationDays} Days",
                        style = MaterialTheme.typography.titleSmall,
                        color = AuroraCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = draft.durationDays.toFloat(),
                    onValueChange = { onUpdateDuration(it.roundToInt()) },
                    valueRange = 1f..14f,
                    steps = 12,
                    colors = SliderDefaults.colors(
                        thumbColor = AuroraCyan,
                        activeTrackColor = AuroraCyan,
                        inactiveTrackColor = SlateBorder
                    ),
                    modifier = Modifier.testTag("promo_duration_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Budget (BDT ৳)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(
                        "৳${draft.budgetBdt} BDT",
                        style = MaterialTheme.typography.titleSmall,
                        color = MintTeal,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = draft.budgetBdt.toFloat(),
                    onValueChange = {
                        val stepped = ((it / 100f).roundToInt() * 100).coerceIn(200, 5000)
                        onUpdateBudget(stepped)
                    },
                    valueRange = 200f..5000f,
                    colors = SliderDefaults.colors(
                        thumbColor = MintTeal,
                        activeTrackColor = MintTeal,
                        inactiveTrackColor = SlateBorder
                    ),
                    modifier = Modifier.testTag("promo_budget_slider")
                )
            }
        }

        // Estimated Reach Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SlateElevated,
            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(AuroraCyan.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = AuroraCyan)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Estimated Reach",
                        style = MaterialTheme.typography.labelSmall,
                        color = IceBlueTint
                    )
                    Text(
                        text = draft.estimatedReachRange,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("promo_estimated_reach")
                    )
                    Text(
                        text = "৳${draft.budgetBdt} total • ${draft.durationDays} days",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        Text(
            text = "Choose Payment Method (Send Money)",
            style = MaterialTheme.typography.titleSmall,
            color = IceBlueTint
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WalletOptionButton(
                    method = PaymentMethod.BKASH,
                    containerColor = BkashMagenta,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pay_bkash_button"),
                    onClick = { onSelectPaymentMethod(PaymentMethod.BKASH) }
                )
                WalletOptionButton(
                    method = PaymentMethod.NAGAD,
                    containerColor = NagadOrange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pay_nagad_button"),
                    onClick = { onSelectPaymentMethod(PaymentMethod.NAGAD) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WalletOptionButton(
                    method = PaymentMethod.ROCKET,
                    containerColor = RocketPurple,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pay_rocket_button"),
                    onClick = { onSelectPaymentMethod(PaymentMethod.ROCKET) }
                )
                WalletOptionButton(
                    method = PaymentMethod.UPAY,
                    containerColor = UpayBlue,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pay_upay_button"),
                    onClick = { onSelectPaymentMethod(PaymentMethod.UPAY) }
                )
            }
        }
    }
}

@Composable
private fun WalletOptionButton(
    method: PaymentMethod,
    containerColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White
        ),
        modifier = modifier.height(54.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.AccountBalanceWallet,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = method.displayName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SendMoneyInstructionsContent(
    draft: PromotionDraft,
    method: PaymentMethod,
    onBack: () -> Unit,
    onCopiedNumber: () -> Unit,
    onSubmitPayment: (senderPhone: String, transactionId: String) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val (brandColor, brandDark) = when (method) {
        PaymentMethod.BKASH -> BkashMagenta to BkashMagentaDark
        PaymentMethod.NAGAD -> NagadOrange to NagadOrangeDark
        PaymentMethod.ROCKET -> RocketPurple to RocketPurpleDark
        PaymentMethod.UPAY -> UpayBlue to UpayBlueDark
    }

    var senderPhone by remember { mutableStateOf("") }
    var transactionId by remember { mutableStateOf("") }

    val digitsOnlyPhone = senderPhone.filter { it.isDigit() }
    val isPhoneValid = digitsOnlyPhone.length in 10..13
    val isTrxValid = transactionId.trim().length >= 4

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
            .testTag("send_money_modal"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(brandColor, brandDark)))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("checkout_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "${method.displayName} Send Money",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Personal Wallet Payment",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = "৳${draft.budgetBdt} BDT",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SlateCard,
            border = BorderStroke(1.2.dp, brandColor.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Send Money Instructions",
                    style = MaterialTheme.typography.titleSmall,
                    color = IceBlueTint,
                    fontWeight = FontWeight.Bold
                )
                SummaryRow("Payment Type", "Send Money")
                SummaryRow("Payable Amount", "৳${draft.budgetBdt} BDT")
                HorizontalDivider(color = SlateBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Personal Number",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = VIBNESS_SEND_MONEY_NUMBER,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("personal_send_money_number")
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(VIBNESS_SEND_MONEY_NUMBER))
                            onCopiedNumber()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brandColor),
                        modifier = Modifier.testTag("copy_number_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy Number",
                            tint = brandColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Number", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        OutlinedTextField(
            value = senderPhone,
            onValueChange = { if (it.length <= 13) senderPhone = it },
            label = { Text("Sender Phone Number") },
            placeholder = { Text("01XXXXXXXXX", color = TextMuted) },
            leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = brandColor) },
            supportingText = {
                if (senderPhone.isNotEmpty() && !isPhoneValid) {
                    Text("Enter a valid phone number (e.g. 017XXXXXXXX)", color = RoseError)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = brandColor,
                unfocusedBorderColor = SlateBorder,
                focusedContainerColor = SlateCard,
                unfocusedContainerColor = SlateCard,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sender_phone_input")
        )

        OutlinedTextField(
            value = transactionId,
            onValueChange = { transactionId = it },
            label = { Text("Transaction ID (TrxID)") },
            placeholder = { Text("e.g. BKH84X92LP", color = TextMuted) },
            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = brandColor) },
            supportingText = {
                if (transactionId.isNotEmpty() && !isTrxValid) {
                    Text("Enter at least 4 characters from your ${method.displayName} SMS TrxID", color = RoseError)
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = brandColor,
                unfocusedBorderColor = SlateBorder,
                focusedContainerColor = SlateCard,
                unfocusedContainerColor = SlateCard,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("trx_id_input")
        )

        Button(
            onClick = { onSubmitPayment(digitsOnlyPhone, transactionId) },
            enabled = isPhoneValid && isTrxValid,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = brandColor,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("submit_payment_button")
        ) {
            Text(
                text = "Submit Payment",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PromotionReceiptContent(
    info: PromotionInfo,
    postSnippet: String,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)
            .testTag("promotion_receipt_modal"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(EmeraldSuccess.copy(alpha = 0.18f))
                .border(1.5.dp, EmeraldSuccess, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Submitted",
                tint = EmeraldSuccess,
                modifier = Modifier.size(38.dp)
            )
        }

        Text(
            text = info.statusLabel,
            style = MaterialTheme.typography.titleLarge,
            color = EmeraldSuccess,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Your Send Money record has been saved to Cloud Firestore and attached to your post.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = SlateCard,
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryRow("Method", "${info.paymentMethod.displayName} (Send Money)")
                SummaryRow("Sent To", info.receiverNumber)
                SummaryRow("Sender Phone", info.senderPhoneNumber)
                SummaryRow("TrxID", info.transactionId)
                SummaryRow("Amount", "৳${info.budgetBdt} BDT (${info.durationDays}d)")
                if (postSnippet.isNotBlank()) {
                    SummaryRow("Post", postSnippet.take(32))
                }
            }
        }

        OutlinedButton(
            onClick = onDone,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, AuroraCyan),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("receipt_done_button")
        ) {
            Text(
                text = "Done",
                style = MaterialTheme.typography.titleSmall,
                color = IceBlueTint,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
