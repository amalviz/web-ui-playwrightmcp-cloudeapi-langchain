<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>AI Test Automation Report</title>
<style>
  * { box-sizing: border-box; margin: 0; padding: 0; }
  body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; background: #f5f6fa; color: #2d3436; }
  .header { background: linear-gradient(135deg, #6c5ce7, #a29bfe); color: white; padding: 32px; }
  .header h1 { font-size: 28px; font-weight: 700; margin-bottom: 8px; }
  .header p { opacity: 0.85; font-size: 14px; }
  .summary { display: flex; gap: 16px; padding: 24px 32px; flex-wrap: wrap; }
  .stat-card { background: white; border-radius: 12px; padding: 20px 28px; flex: 1; min-width: 160px;
               box-shadow: 0 2px 8px rgba(0,0,0,0.08); text-align: center; }
  .stat-card .value { font-size: 36px; font-weight: 700; }
  .stat-card .label { font-size: 13px; color: #636e72; margin-top: 4px; }
  .stat-card.pass .value { color: #00b894; }
  .stat-card.fail .value { color: #d63031; }
  .stat-card.info .value { color: #6c5ce7; }
  .scenarios { padding: 0 32px 32px; display: flex; flex-direction: column; gap: 16px; }
  .scenario { background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); overflow: hidden; }
  .scenario-header { display: flex; align-items: center; gap: 12px; padding: 16px 20px; cursor: pointer;
                     border-bottom: 1px solid #f0f0f0; }
  .scenario-header:hover { background: #fafafa; }
  .badge { padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; }
  .badge.pass { background: #d4edda; color: #155724; }
  .badge.fail { background: #f8d7da; color: #721c24; }
  .scenario-name { font-weight: 600; font-size: 16px; flex: 1; }
  .scenario-meta { font-size: 12px; color: #636e72; }
  .scenario-body { padding: 16px 20px; display: none; }
  .scenario-body.open { display: block; }
  .url-bar { font-family: monospace; font-size: 12px; background: #f5f6fa; padding: 6px 12px;
             border-radius: 6px; margin-bottom: 12px; color: #6c5ce7; }
  .tags { display: flex; gap: 6px; flex-wrap: wrap; margin-bottom: 12px; }
  .tag { background: #e8ecff; color: #6c5ce7; padding: 2px 8px; border-radius: 12px; font-size: 11px; }
  table { width: 100%; border-collapse: collapse; font-size: 13px; margin-bottom: 16px; }
  th { background: #f8f9fa; padding: 8px 12px; text-align: left; font-weight: 600; color: #636e72;
       font-size: 11px; text-transform: uppercase; letter-spacing: 0.5px; border-bottom: 2px solid #e9ecef; }
  td { padding: 8px 12px; border-bottom: 1px solid #f0f0f0; vertical-align: top; }
  tr:last-child td { border-bottom: none; }
  tr.step-fail td { background: #fff5f5; }
  tr.step-pass td { background: #f8fff8; }
  .step-icon { font-size: 16px; }
  .tool-name { font-family: monospace; background: #f5f6fa; padding: 2px 6px; border-radius: 4px; font-size: 12px; }
  .output { font-family: monospace; font-size: 11px; color: #2d3436; max-width: 500px;
            white-space: pre-wrap; word-break: break-word; }
  .failure-box { background: #fff5f5; border-left: 4px solid #d63031; padding: 12px 16px;
                 border-radius: 0 8px 8px 0; margin-bottom: 16px; font-size: 13px; }
  .summary-box { background: #f0f4ff; border-left: 4px solid #6c5ce7; padding: 12px 16px;
                 border-radius: 0 8px 8px 0; font-size: 13px; white-space: pre-wrap; }
  .token-info { font-size: 11px; color: #636e72; margin-top: 8px; }
  .screenshots { margin-top: 12px; }
  .screenshots h4 { font-size: 12px; color: #636e72; margin-bottom: 8px; text-transform: uppercase; letter-spacing: 0.5px; }
  .screenshots img { max-width: 100%; border-radius: 8px; border: 1px solid #e9ecef; margin-bottom: 8px; }
  .footer { text-align: center; padding: 24px; color: #b2bec3; font-size: 12px; }
  .expand-icon { transition: transform 0.2s; font-size: 12px; color: #b2bec3; }
  .expand-icon.rotated { transform: rotate(180deg); }
</style>
</head>
<body>

<div class="header">
  <h1>AI Web Test Report</h1>
  <p>Generated: ${generatedAt} &nbsp;|&nbsp; Java + Playwright + Claude AI</p>
</div>

<div class="summary">
  <div class="stat-card">
    <div class="value">${totalScenarios}</div>
    <div class="label">Total Scenarios</div>
  </div>
  <div class="stat-card pass">
    <div class="value">${totalPassed}</div>
    <div class="label">Passed</div>
  </div>
  <div class="stat-card fail">
    <div class="value">${totalFailed}</div>
    <div class="label">Failed</div>
  </div>
  <div class="stat-card info">
    <div class="value">${(totalDurationMs / 1000)?string["0.0"]}s</div>
    <div class="label">Total Duration</div>
  </div>
  <div class="stat-card info">
    <div class="value">${totalInputTokens + totalOutputTokens}</div>
    <div class="label">Total Tokens Used</div>
  </div>
</div>

<div class="scenarios">
<#list reports as report>
  <#assign sc = report.scenario>
  <#assign idx = report?index>
  <div class="scenario">
    <div class="scenario-header" onclick="toggle(${idx})">
      <span class="badge ${report.passed?then('pass','fail')}">${report.passed?then('PASS','FAIL')}</span>
      <span class="scenario-name">${sc.name}</span>
      <span class="scenario-meta">${report.steps?size} steps &nbsp;|&nbsp; ${(report.durationMs / 1000)?string["0.0"]}s</span>
      <span class="expand-icon" id="icon-${idx}">&#9660;</span>
    </div>
    <div class="scenario-body" id="body-${idx}">
      <#if sc.url?has_content>
      <div class="url-bar">&#127760; ${sc.url}</div>
      </#if>
      <#if sc.tags?has_content>
      <div class="tags">
        <#list sc.tags as tag><span class="tag">${tag}</span></#list>
      </div>
      </#if>

      <#if !report.passed && report.failureReason?has_content>
      <div class="failure-box">
        <strong>Failure:</strong> ${report.failureReason}
      </div>
      </#if>

      <table>
        <thead>
          <tr>
            <th style="width:32px"></th>
            <th>Tool</th>
            <th>Parameters</th>
            <th>Output</th>
            <th style="width:70px">Duration</th>
          </tr>
        </thead>
        <tbody>
        <#list report.steps as step>
          <tr class="${step.success?then('step-pass','step-fail')}">
            <td class="step-icon">${step.success?then('&#10003;','&#10007;')}</td>
            <td><span class="tool-name">${step.toolName}</span></td>
            <td class="output"><#list step.inputParams?keys as k>${k}: ${step.inputParams[k]?string}<#sep>, </#sep></#list></td>
            <td class="output">${step.output!""}</td>
            <td style="color:#636e72">${step.durationMs}ms</td>
          </tr>
        </#list>
        </tbody>
      </table>

      <#if report.claudeSummary?has_content>
      <div class="summary-box"><strong>Claude Summary:</strong>
${report.claudeSummary}</div>
      </#if>

      <div class="token-info">
        Tokens: ${report.totalInputTokens} in / ${report.totalOutputTokens} out
        &nbsp;|&nbsp; Source: ${sc.sourceFile}
      </div>

      <#if report.screenshotPaths?has_content>
      <div class="screenshots">
        <h4>Screenshots</h4>
        <#list report.screenshotPaths as path>
        <div style="font-family:monospace;font-size:11px;color:#636e72;margin-bottom:4px;">${path}</div>
        </#list>
      </div>
      </#if>
    </div>
  </div>
</#list>
</div>

<div class="footer">
  AI Web Test Automation &mdash; Java + Playwright + Claude API
</div>

<script>
function toggle(idx) {
  var body = document.getElementById('body-' + idx);
  var icon = document.getElementById('icon-' + idx);
  if (body.classList.contains('open')) {
    body.classList.remove('open');
    icon.classList.remove('rotated');
  } else {
    body.classList.add('open');
    icon.classList.add('rotated');
  }
}
// Auto-expand failed scenarios
document.addEventListener('DOMContentLoaded', function() {
  document.querySelectorAll('.badge.fail').forEach(function(badge) {
    var header = badge.closest('.scenario-header');
    if (header) header.click();
  });
});
</script>
</body>
</html>
