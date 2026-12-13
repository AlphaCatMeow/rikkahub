package me.rerere.rikkahub.data.datastore

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import me.rerere.ai.provider.ProviderSetting
import me.rerere.rikkahub.R
import kotlin.uuid.Uuid

/**
 * 推荐的提供商列表，在提供商设置页右上角的推荐 Sheet 中展示。
 *
 * 推荐 Sheet 和提供商列表展示 [ProviderSetting.shortDescription]，
 * 添加后的提供商详情页展示带链接的完整 [ProviderSetting.description]。
 */
val RECOMMENDED_PROVIDERS: List<ProviderSetting> = listOf(
    ProviderSetting.OpenAI(
        id = Uuid.parse("3de58b04-7ac6-4f25-8880-2e2638aeb1d6"),
        name = "STA1N API🍪",
        baseUrl = "https://sta1n.ai/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = stringResource(R.string.provider_sta1n_description),
                DescriptionLink(prefix = stringResource(R.string.provider_desc_website_prefix), text = "https://sta1n.ai", url = "https://sta1n.ai"),
            )
        },
        shortDescription = {
            ShortDescription(stringResource(R.string.provider_sta1n_description))
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("228e2443-f3bb-4222-970c-2c800aff514d"),
        name = "钠API",
        baseUrl = "https://naapi.cc/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = stringResource(R.string.provider_naapi_description),
                DescriptionLink(
                    prefix = stringResource(R.string.provider_desc_website_prefix),
                    text = "https://naapi.cc",
                    url = "https://naapi.cc/register?aff=rikkahub"
                ),
                DescriptionLink(
                    prefix = stringResource(R.string.provider_desc_topup_prefix),
                    text = "https://naapi.cc/console/topup",
                    url = "https://naapi.cc/console/topup"
                ),
            )
        },
        shortDescription = {
            ShortDescription(stringResource(R.string.provider_naapi_short_description))
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("2a05506f-3a59-450a-a493-33a82bc85a81"),
        name = "APIMart",
        baseUrl = "https://api.apimart.ai/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = stringResource(R.string.provider_apimart_description),
                DescriptionLink(text = stringResource(R.string.provider_apimart_signup_link), url = "https://go.apimart.ai/gh-rikkahub"),
            )
        },
        shortDescription = {
            ShortDescription(stringResource(R.string.provider_apimart_short_description))
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("aecf04fd-cb5c-4582-aed2-e8bf393923fd"),
        name = "随想AI网关",
        baseUrl = "https://sui-xiang.com/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = stringResource(R.string.provider_suixiang_description),
                DescriptionLink(prefix = stringResource(R.string.provider_desc_website_prefix), text = "https://sui-xiang.com", url = "https://sui-xiang.com"),
            )
        },
        shortDescription = {
            ShortDescription(stringResource(R.string.provider_suixiang_recommended_short_description))
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("afbc54ad-807e-4455-9594-7d7a546356ad"),
        name = "MaruCode",
        baseUrl = "https://api.muteki.site/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = stringResource(R.string.provider_marucode_description),
                DescriptionLink(
                    text = stringResource(R.string.provider_marucode_signup_link),
                    url = "https://api.muteki.site/register?aff=Rikkahub&promo=Rikkahub"
                ),
                DescriptionLink(text = stringResource(R.string.provider_marucode_image_studio_link), url = "https://images-2.muteki.site"),
            )
        },
        shortDescription = {
            ShortDescription(stringResource(R.string.provider_marucode_short_description))
        },
        useResponseApi = true,
    ),
)

private data class DescriptionLink(
    val prefix: String = "",
    val text: String,
    val url: String,
)

@Composable
private fun FullDescription(text: String, vararg links: DescriptionLink) {
    val linkColor = MaterialTheme.colorScheme.primary
    Text(
        text = buildAnnotatedString {
            append(text)
            links.forEach { link ->
                appendLine()
                append(link.prefix)
                withLink(LinkAnnotation.Url(link.url)) {
                    withStyle(SpanStyle(linkColor)) {
                        append(link.text)
                    }
                }
            }
        }
    )
}

@Composable
private fun ShortDescription(text: String) {
    Text(
        text = text,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}
