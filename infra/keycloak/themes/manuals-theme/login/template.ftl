<#macro registrationLayout bodyClass="" displayInfo=false displayMessage=true displayRequiredFields=false>
<!DOCTYPE html>
<html class="${properties.kcHtmlClass!}"<#if realm.internationalizationEnabled> lang="${locale.currentLanguageTag}"</#if>>
<head>
    <meta charset="utf-8">
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <meta name="robots" content="noindex, nofollow">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <#if properties.meta?has_content>
        <#list properties.meta?split(' ') as meta>
            <meta name="${meta?split('==')[0]}" content="${meta?split('==')[1]}"/>
        </#list>
    </#if>
    <title>${msg("loginTitle",(realm.displayName!''))}</title>
    <link rel="icon" href="${url.resourcesPath}/img/favicon.ico" />
    <#if properties.stylesCommon?has_content>
        <#list properties.stylesCommon?split(' ') as style>
            <link href="${url.resourcesCommonPath}/${style}" rel="stylesheet" />
        </#list>
    </#if>
    <#if properties.styles?has_content>
        <#list properties.styles?split(' ') as style>
            <link href="${url.resourcesPath}/${style}" rel="stylesheet" />
        </#list>
    </#if>
</head>

<body class="login-pf ${properties.kcBodyClass!}">
    <div class="login-pf-page">
        <#-- Language Selector -->
        <#if realm.internationalizationEnabled && locale.supported?size gt 1>
            <div id="kc-locale">
                <div id="kc-locale-wrapper">
                    <button id="kc-current-locale-link" type="button" onclick="toggleLocaleDropdown(event)">${locale.current}</button>
                    <ul id="kc-locale-dropdown">
                        <#list locale.supported as l>
                            <li><a href="${l.url}">${l.label}</a></li>
                        </#list>
                    </ul>
                </div>
            </div>
            <script>
                function toggleLocaleDropdown(event) {
                    event.preventDefault();
                    event.stopPropagation();
                    var dropdown = document.getElementById('kc-locale-dropdown');
                    dropdown.classList.toggle('show');
                }
                
                // Close dropdown when clicking outside
                document.addEventListener('click', function(event) {
                    var localeWrapper = document.getElementById('kc-locale-wrapper');
                    var dropdown = document.getElementById('kc-locale-dropdown');
                    if (localeWrapper && dropdown && !localeWrapper.contains(event.target)) {
                        dropdown.classList.remove('show');
                    }
                });
            </script>
        </#if>

        <div class="container-fluid">
            <div class="row">
                <div class="col-sm-12">
                    <div id="kc-login" class="card-pf">
                        <header id="kc-header">
                            <div id="kc-header-wrapper">
                                <#nested "header">
                            </div>
                        </header>

                        <div class="card-pf-body">
                            <div id="kc-content">
                                <div id="kc-content-wrapper">
                                    <#-- Alert Messages -->
                                    <#if displayMessage && message?has_content && (message.type != 'warning' || !isAppInitiatedAction??)>
                                        <div class="alert alert-${message.type}">
                                            <#if message.type = 'success'><span class="pficon pficon-ok"></span></#if>
                                            <#if message.type = 'warning'><span class="pficon pficon-warning-triangle-o"></span></#if>
                                            <#if message.type = 'error'><span class="pficon pficon-error-circle-o"></span></#if>
                                            <#if message.type = 'info'><span class="pficon pficon-info"></span></#if>
                                            <span class="kc-feedback-text">${kcSanitize(message.summary)?no_esc}</span>
                                        </div>
                                    </#if>

                                    <#nested "form">

                                    <#if auth?has_content && auth.showTryAnotherWayLink()>
                                        <form id="kc-select-try-another-way-form" action="${url.loginAction}" method="post">
                                            <div class="try-another-way">
                                                <input type="hidden" name="tryAnotherWay" value="on"/>
                                                <a href="#" id="try-another-way" onclick="document.forms['kc-select-try-another-way-form'].submit();return false;">${msg("doTryAnotherWay")}</a>
                                            </div>
                                        </form>
                                    </#if>

                                    <#nested "socialProviders">

                                    <#if displayInfo>
                                        <div id="kc-info">
                                            <div id="kc-info-wrapper">
                                                <#nested "info">
                                            </div>
                                        </div>
                                    </#if>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>
</#macro>
